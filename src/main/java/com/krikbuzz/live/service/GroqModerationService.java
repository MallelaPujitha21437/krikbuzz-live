package com.krikbuzz.live.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GroqModerationService {

	private final RestClient restClient;
	private final ObjectMapper objectMapper;

	public GroqModerationService(@Value("${groq.api-key}") String apiKey) {

		this.restClient = RestClient.builder().baseUrl("https://api.groq.com/openai/v1")
				.defaultHeader("Authorization", "Bearer " + apiKey).defaultHeader("Content-Type", "application/json")
				.build();

		this.objectMapper = new ObjectMapper();
	}

	public boolean isMessageAllowed(String message) {

		String policy = """
				You are a cricket fan chat content moderator.

				Reject messages containing:
				- Abusive or hateful language.
				- Harassment, threats or personal attacks.
				- Sexual or explicit content.
				- Discriminatory or violent content.

				Allow:
				- Normal cricket discussions.
				- Friendly jokes and celebrations.
				- Respectful criticism of players and teams.

				Return JSON only in this format:
				{"violation": 0}

				Use violation 1 for inappropriate messages.
				Use violation 0 for acceptable messages.
				""";

		Map<String, Object> request = Map.of("model", "openai/gpt-oss-safeguard-20b", "messages",
				List.of(Map.of("role", "system", "content", policy), Map.of("role", "user", "content", message)),
				"response_format", Map.of("type", "json_object"), "max_completion_tokens", 256);

		JsonNode response = restClient.post().uri("/chat/completions").body(request).retrieve().body(JsonNode.class);

		if (response == null) {
			throw new IllegalStateException("Empty moderation response");
		}

		String result = response.path("choices").path(0).path("message").path("content").asText();

		try {
			JsonNode moderation = objectMapper.readTree(result);
			return moderation.path("violation").asInt(1) == 0;
		} catch (Exception exception) {
			throw new IllegalStateException("Invalid moderation response", exception);
		}
	}
}