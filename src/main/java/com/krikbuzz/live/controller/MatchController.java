package com.krikbuzz.live.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.dto.MatchResponse;
import com.krikbuzz.live.service.DemoMatchSimulator;
import com.krikbuzz.live.service.MatchService;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;
    private final DemoMatchSimulator demoMatchSimulator;

    public MatchController(
            MatchService matchService,
            DemoMatchSimulator demoMatchSimulator) {

        this.matchService = matchService;
        this.demoMatchSimulator = demoMatchSimulator;
    }

    @GetMapping
    public List<MatchResponse> getAllMatches() {
        return matchService.getAllMatches();
    }

    // Admin-only manual delivery simulation.
    @PostMapping("/{matchId}/simulate")
    public BallResponse simulateNextBall(
            @PathVariable String matchId) {

        return demoMatchSimulator.simulateNextBall(matchId);
    }
}