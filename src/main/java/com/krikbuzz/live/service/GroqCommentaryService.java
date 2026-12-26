
package com.krikbuzz.live.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;

@Service
public class GroqCommentaryService {

    private final RestClient restClient;

    public GroqCommentaryService(@Value("${groq.api-key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String generateCommentary(String batsman, String bowler,
            int runs, boolean wicket, int extras) {

        String prompt = """
                You are an energetic professional cricket commentator.

                Generate one short, exciting commentary sentence
                for this delivery.

                Match details:
                Batsman: %s
                Bowler: %s
                Runs: %d
                Wicket: %s
                Extras: %d

                Rules:
                - Write only one sentence.
                - Use simple English.
                - Be exciting but realistic.
                - Do not invent events or player actions.
                - Only describe the supplied delivery.
                """.formatted(batsman, bowler, runs, wicket, extras);

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7,
                "max_completion_tokens", 100
        );

        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            throw new IllegalStateException("Empty commentary response");
        }

        String commentary = response.path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asText();

        if (commentary == null || commentary.isBlank()) {
            throw new IllegalStateException("Commentary generation failed");
        }

        return commentary.trim();
    }
}
