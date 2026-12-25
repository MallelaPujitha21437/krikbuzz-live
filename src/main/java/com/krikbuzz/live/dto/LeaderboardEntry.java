package com.krikbuzz.live.dto;

public class LeaderboardEntry {

    private Integer rank;
    private Long userId;
    private String name;
    private Integer totalPoints;

    public LeaderboardEntry(Integer rank, Long userId, String name,
            Integer totalPoints) {
        this.rank = rank;
        this.userId = userId;
        this.name = name;
        this.totalPoints = totalPoints;
    }

    public Integer getRank() {
        return rank;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }
}