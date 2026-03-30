package com.inovace.template.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inovace.template.common.Constants;
import com.inovace.template.common.util.AnalysisHelper;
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
    private final AnalysisHelper analysisHelper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.chat.options.model}")
    private String chatOptionsModel;

    public GeminiLogAnalysisImpl(WebClient.Builder builder,
                                 AnalysisHelper analysisHelper) {
        this.webClient = builder
                .baseUrl(Constants.GOOGLE_LLM_URL)
                .build();
        this.analysisHelper = analysisHelper;
    }

    public LogResponseDto analyzeLogs(LogBodyDto logBody) {
        try {
            String formattedLogs = analysisHelper.logFormatter(logBody.getLogs());

            String prompt = analysisHelper.generatePrompt(formattedLogs);

            String requestBody = analysisHelper.generateRequestBody(prompt);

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

            return analysisHelper.responseMapper(response);

        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze logs", e);
        }
    }
}