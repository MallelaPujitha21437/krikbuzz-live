package com.krikbuzz.live.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.live.dto.CricketMatchResponse;
import com.krikbuzz.live.service.CricketDataService;

@RestController
@RequestMapping("/api/cricket")
public class CricketController {

    private final CricketDataService cricketDataService;

    public CricketController(CricketDataService cricketDataService) {
        this.cricketDataService = cricketDataService;
    }

    @GetMapping("/matches")
    public List<CricketMatchResponse> getLiveMatches() {
        return cricketDataService.getLiveMatches();
    }
}