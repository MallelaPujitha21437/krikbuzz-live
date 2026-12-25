package com.krikbuzz.live.dto;

public class PredictionResponse {

    private Long id;
    private String matchId;
    private Integer innings;
    private Integer over;
    private String bucket;
    private Integer points;
    private Boolean settled;

    public PredictionResponse(Long id, String matchId, Integer innings,
            Integer over, String bucket, Integer points, Boolean settled) {
        this.id = id;
        this.matchId = matchId;
        this.innings = innings;
        this.over = over;
        this.bucket = bucket;
        this.points = points;
        this.settled = settled;
    }

    public Long getId() {
        return id;
    }

    public String getMatchId() {
        return matchId;
    }

    public Integer getInnings() {
        return innings;
    }

    public Integer getOver() {
        return over;
    }

    public String getBucket() {
        return bucket;
    }

    public Integer getPoints() {
        return points;
    }

    public Boolean getSettled() {
        return settled;
    }
}