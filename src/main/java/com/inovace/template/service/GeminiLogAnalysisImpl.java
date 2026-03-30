package com.inovace.template.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inovace.template.common.Constants;
import com.inovace.template.domain.dto.LogBodyDto;
import com.inovace.template.domain.dto.LogObjectDto;
import com.inovace.template.domain.dto.LogResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GeminiLogAnalysisImpl implements LogAnalysisService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api-key}")
    private String apiKey;

    @Value("${gemini.chat.options.model}")
    private String chatOptionsModel;

    public GeminiLogAnalysisImpl(WebClient.Builder builder, ObjectMapper objectMapper) {
        this.webClient = builder
                .baseUrl(Constants.GOOGLE_LLM_URL)
                .build();
        this.objectMapper = objectMapper;
    }

    public LogResponseDto analyzeLogs(LogBodyDto logBody) {
        try {
            String formattedLogs = logFormatter(logBody.getLogs());

            String prompt = generatePrompt(formattedLogs);

            String requestBody = generateRequestBody(prompt);

            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path(Constants.GOOGLE_LLM_API_VERSION+chatOptionsModel+":generateContent")
                            .queryParam("key", apiKey)
                            .build())
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String content = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            return objectMapper.readValue(content, LogResponseDto.class);

        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze logs", e);
        }
    }

    public String logFormatter(List<LogObjectDto> logs) {
        return logs.stream()
                .map(log -> String.format("[%s] %s %s: %s",
                        log.getTimestamp(),
                        log.getLevel(),
                        log.getService(),
                        log.getMessage()))
                .collect(Collectors.joining("\n"));
    }

    public String generatePrompt(String formattedLogs) {
        String promptIntro = """
                You are an expert SRE. Identify recurring errors, unusual patterns, or potential causal relationships by analyzing the following logs and return a JSON object\s
                matching this structure:\s
                {
                "summary": "High level summary",
                "keyErrorSignatures": ["error 1", "error 2"],
                "recommendation": "Technical fix"
                }
                Rules:
                - No explanation
                - No markdown
                - Only JSON

                LOG DATA:
                %s
                """;
        String finalPrompt = promptIntro.formatted(formattedLogs);
        System.out.println(finalPrompt);
        return finalPrompt;
    }

    public String generateRequestBody(String prompt) {
        String intialRequest = """
                {
                  "contents": [
                    {
                      "parts": [
                        { "text": "%s" }
                      ]
                    }
                  ]
                }
                """;
        String requestBody = intialRequest.formatted(prompt.replace("\"", "\\\""));
        System.out.println(requestBody);
        return requestBody;
    }
}