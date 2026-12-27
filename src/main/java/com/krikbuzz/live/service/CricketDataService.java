
package com.krikbuzz.live.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.live.dto.CricketMatchResponse;
import com.krikbuzz.live.dto.CricketMatchResponse.InningsScore;

@Service
public class CricketDataService {

    private static final Duration CACHE_DURATION = Duration.ofMinutes(1);

    private final String apiKey;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private List<CricketMatchResponse> cachedMatches;
    private Instant lastFetchedAt;

    public CricketDataService(
            @Value("${cricket.api-key}") String apiKey,
            @Value("${cricket.base-url}") String baseUrl) {

        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public synchronized List<CricketMatchResponse> getLiveMatches() {

        if (cachedMatches != null
                && lastFetchedAt != null
                && Instant.now().isBefore(lastFetchedAt.plus(CACHE_DURATION))) {
            return cachedMatches;
        }

        try {
            String encodedApiKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);

            URI uri = URI.create(
                    baseUrl + "/currentMatches?apikey=" + encodedApiKey + "&offset=0");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "CricketData API returned HTTP " + response.statusCode());
            }

            JsonNode root = objectMapper.readTree(response.body());

            if (!"success".equalsIgnoreCase(root.path("status").asText())) {
                throw new IllegalStateException(
                        "CricketData API request was unsuccessful");
            }

            List<CricketMatchResponse> matches = new ArrayList<>();

            for (JsonNode match : root.path("data")) {

                boolean matchStarted = match.path("matchStarted").asBoolean(false);
                boolean matchEnded = match.path("matchEnded").asBoolean(false);

                List<String> teams = new ArrayList<>();

                for (JsonNode team : match.path("teams")) {
                    teams.add(team.asText());
                }

                List<InningsScore> scores = new ArrayList<>();

                for (JsonNode score : match.path("score")) {
                    scores.add(new InningsScore(
                            score.path("inning").asText(""),
                            score.path("r").asInt(0),
                            score.path("w").asInt(0),
                            score.path("o").asDouble(0.0)));
                }

                matches.add(new CricketMatchResponse(
                        match.path("id").asText(),
                        match.path("name").asText(),
                        match.path("matchType").asText(),
                        match.path("status").asText(),
                        match.path("venue").asText(),
                        match.path("date").asText(),
                        teams,
                        scores,
                        matchStarted,
                        matchEnded));
            }

            cachedMatches = List.copyOf(matches);
            lastFetchedAt = Instant.now();

            return cachedMatches;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to retrieve cricket matches", exception);
        }
    }
}
