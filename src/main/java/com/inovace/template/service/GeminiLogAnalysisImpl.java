package com.inovace.template.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inovace.template.common.Constants;
import com.inovace.template.domain.dto.LogBodyDto;
import com.inovace.template.domain.dto.LogResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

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
            String formattedLogs = logBody.getLogs().stream()
                    .map(log -> String.format("[%s] %s %s: %s",
                            log.getTimestamp(),
                            log.getLevel(),
                            log.getService(),
                            log.getMessage()))
                    .collect(Collectors.joining("\n"));

            String prompt = """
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
                """.formatted(formattedLogs);

            String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        { "text": "%s" }
                      ]
                    }
                  ]
                }
                """.formatted(prompt.replace("\"", "\\\""));

            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/models/"+chatOptionsModel+":generateContent")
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
}