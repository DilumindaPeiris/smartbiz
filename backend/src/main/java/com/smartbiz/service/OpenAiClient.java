package com.smartbiz.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Lightweight client for OpenAI's Chat Completions API using Spring Boot 3's RestClient.
 * If OPENAI_API_KEY is not configured yet, returns a clear fallback response so local testing
 * and UI development never crash.
 */
@Service
public class OpenAiClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public record ChatResult(String content, String model, int tokensUsed) {}

    public OpenAiClient(
            @Value("${app.openai.api-key:}") String apiKey,
            @Value("${app.openai.model:gpt-4o-mini}") String model
    ) {
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .build();
    }

    @SuppressWarnings("unchecked")
    public ChatResult chat(String systemPrompt, String userPrompt) {
        if (apiKey.isBlank()) {
            String fallback = "[Demo Mode — OPENAI_API_KEY not set in .env]\n\n"
                    + "Prompt received: " + userPrompt + "\n\n"
                    + "Add your real OpenAI API key to .env (OPENAI_API_KEY=sk-...) and restart Spring Boot "
                    + "to receive live GPT responses.";
            return new ChatResult(fallback, model + "-demo", 0);
        }

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "temperature", 0.5,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        Map<String, Object> response = restClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Empty response from OpenAI API");
        }

        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("OpenAI API returned no choices");
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String content = message != null ? String.valueOf(message.get("content")) : "";

        int tokensUsed = 0;
        Map<String, Object> usage = (Map<String, Object>) response.get("usage");
        if (usage != null && usage.get("total_tokens") instanceof Number num) {
            tokensUsed = num.intValue();
        }

        return new ChatResult(content.trim(), model, tokensUsed);
    }
}
