package com.krikbuzz.live.dto;

import java.time.LocalDateTime;

public class ChatMessageResponse {

    private Long id;
    private String matchId;
    private Long userId;
    private String userName;
    private String message;
    private LocalDateTime createdAt;

    public ChatMessageResponse(
            Long id,
            String matchId,
            Long userId,
            String userName,
            String message,
            LocalDateTime createdAt) {

        this.id = id;
        this.matchId = matchId;
        this.userId = userId;
        this.userName = userName;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getMatchId() {
        return matchId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}