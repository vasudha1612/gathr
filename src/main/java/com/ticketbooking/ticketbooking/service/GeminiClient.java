package com.ticketbooking.ticketbooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    // text is the model's answer; error explains why there is none
    public record Reply(String text, String error) {
    }

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${gemini.api-key:}") String apiKey,
                        @Value("${gemini.model}") String model) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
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
        return Optional.ofNullable(ask(prompt).text());
    }

    // Same call, but says why it failed so the app can show a helpful message
    public Reply ask(String prompt) {
        if (!isConfigured()) {
            return new Reply(null, "The AI key is not set on this server (GEMINI_API_KEY).");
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

            Optional<String> text = extractText(response);
            if (text.isPresent()) {
                return new Reply(text.get(), null);
            }
            return new Reply(null, "The AI returned an empty answer.");
        } catch (RestClientResponseException e) {
            int code = e.getStatusCode().value();
            log.warn("Gemini call failed: HTTP {} {}", code, shorten(e.getResponseBodyAsString()));
            String why;
            if (code == 400) {
                why = "The AI request was rejected (HTTP 400). The model name may be wrong.";
            } else if (code == 401 || code == 403) {
                why = "The AI key was rejected (HTTP " + code + "). Check GEMINI_API_KEY.";
            } else if (code == 404) {
                why = "The AI model was not found (HTTP 404). Check gemini.model.";
            } else if (code == 429) {
                why = "The AI quota or rate limit was reached (HTTP 429). Try again later.";
            } else {
                why = "The AI service returned an error (HTTP " + code + ").";
            }
            return new Reply(null, why);
        } catch (Exception e) {
            // Log the type of failure only, never the key
            log.warn("Gemini call failed: {}", e.getClass().getSimpleName());
            return new Reply(null, "The AI service could not be reached (" + e.getClass().getSimpleName() + ").");
        }
    }

    private String shorten(String text) {
        if (text == null) {
            return "";
        }
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() > 300 ? oneLine.substring(0, 300) + "..." : oneLine;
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
