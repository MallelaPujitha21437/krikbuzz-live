
package com.krikbuzz.live.dto;

import java.time.LocalDateTime;

import com.krikbuzz.live.entity.MatchStatus;

public class MatchResponse {

    private String id;
    private String teamA;
    private String teamB;
    private String venue;
    private MatchStatus status;
    private Integer currentInnings;
    private LocalDateTime createdAt;

    public MatchResponse(
            String id,
            String teamA,
            String teamB,
            String venue,
            MatchStatus status,
            Integer currentInnings,
            LocalDateTime createdAt) {

        this.id = id;
        this.teamA = teamA;
        this.teamB = teamB;
        this.venue = venue;
        this.status = status;
        this.currentInnings = currentInnings;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTeamA() {
        return teamA;
    }

    public String getTeamB() {
        return teamB;
    }

    public String getVenue() {
        return venue;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public Integer getCurrentInnings() {
        return currentInnings;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
