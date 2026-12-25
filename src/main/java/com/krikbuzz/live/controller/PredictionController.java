package com.krikbuzz.live.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.krikbuzz.live.dto.LeaderboardEntry;
import com.krikbuzz.live.dto.PredictionRequest;
import com.krikbuzz.live.dto.PredictionResponse;
import com.krikbuzz.live.service.PredictionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    // Submit a prediction
    @PostMapping("/predictions")
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionResponse createPrediction(
            @PathVariable String matchId,
            @Valid @RequestBody PredictionRequest request,
            Authentication authentication) {

        return predictionService.createPrediction(
                authentication.getName(),
                matchId,
                request
        );
    }

    // Get match leaderboard
    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> getLeaderboard(
            @PathVariable String matchId) {

        return predictionService.getLeaderboard(matchId);
    }
}