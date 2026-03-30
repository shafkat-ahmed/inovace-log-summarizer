package com.inovace.template.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inovace.template.domain.dto.LogObjectDto;
import com.inovace.template.domain.dto.LogResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AnalysisHelper {
    private final ObjectMapper objectMapper;


    public  String logFormatter(List<LogObjectDto> logs) {
        return logs.stream()
                .map(log -> String.format("[%s] %s %s: %s",
                        log.getTimestamp(),
                        log.getLevel(),
                        log.getService(),
                        log.getMessage()))
                .collect(Collectors.joining("\n"));
    }

    public  String generatePrompt(String formattedLogs) {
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

    public  String generateRequestBody(String prompt) {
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
    public LogResponseDto responseMapper(String response) throws JsonProcessingException {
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
    }
}
