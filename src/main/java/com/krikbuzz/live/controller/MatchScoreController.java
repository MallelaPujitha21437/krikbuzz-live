
package com.krikbuzz.live.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.MatchScoreResponse;
import com.krikbuzz.live.service.MatchScoreService;

@RestController
@RequestMapping("/api/matches")
public class MatchScoreController {

    private final MatchScoreService matchScoreService;

    public MatchScoreController(MatchScoreService matchScoreService) {
        this.matchScoreService = matchScoreService;
    }

    @GetMapping("/{id}/score")
    public MatchScoreResponse getMatchScore(
            @PathVariable String id,
            @RequestParam(defaultValue = "1") Integer innings) {

        if (innings < 1 || innings > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Innings must be 1 or 2");
        }

        return matchScoreService.getMatchScore(id, innings);
    }
}