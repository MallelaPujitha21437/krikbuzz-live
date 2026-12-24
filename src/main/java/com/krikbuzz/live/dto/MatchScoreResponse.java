package com.krikbuzz.live.dto;

public class MatchScoreResponse {

    private String matchId;
    private Integer innings;
    private Integer totalRuns;
    private Integer wickets;
    private Integer legalBalls;
    private String overs;

    public MatchScoreResponse(
            String matchId,
            Integer innings,
            Integer totalRuns,
            Integer wickets,
            Integer legalBalls,
            String overs) {

        this.matchId = matchId;
        this.innings = innings;
        this.totalRuns = totalRuns;
        this.wickets = wickets;
        this.legalBalls = legalBalls;
        this.overs = overs;
    }

    public String getMatchId() {
        return matchId;
    }

    public Integer getInnings() {
        return innings;
    }

    public Integer getTotalRuns() {
        return totalRuns;
    }

    public Integer getWickets() {
        return wickets;
    }

    public Integer getLegalBalls() {
        return legalBalls;
    }

    public String getOvers() {
        return overs;
    }
}