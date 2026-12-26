package com.ticketbooking.ticketbooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${gemini.api-key:}") String apiKey,
                        @Value("${gemini.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;

        // Never wait forever for the AI: give up after a few seconds
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .requestFactory(factory)
                .build();
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    // Returns the model's text, or empty if there's no key or anything goes wrong
    public Optional<String> generate(String prompt) {
        if (!isConfigured()) {
            return Optional.empty();
        }
        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));

            Map<String, Object> response = restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            return extractText(response);
        } catch (Exception e) {
            // Log the type of failure only, never the key
            log.warn("Gemini call failed: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    // Response shape: candidates[0].content.parts[*].text
    @SuppressWarnings("unchecked")
    private Optional<String> extractText(Map<String, Object> response) {
        if (response == null || !(response.get("candidates") instanceof List<?> candidates)
                || candidates.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> content = (Map<String, Object>) ((Map<String, Object>) candidates.get(0)).get("content");
        if (content == null || !(content.get("parts") instanceof List<?> parts)) {
            return Optional.empty();
        }
        StringBuilder text = new StringBuilder();
        for (Object part : parts) {
            Map<String, Object> p = (Map<String, Object>) part;
            // Skip the model's "thinking" parts, keep only the answer
            if (p.get("text") instanceof String s && !Boolean.TRUE.equals(p.get("thought"))) {
                text.append(s);
            }
        }
        return text.isEmpty() ? Optional.empty() : Optional.of(text.toString());
    }
}