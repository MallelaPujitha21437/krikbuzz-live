
package com.krikbuzz.live.dto;

import java.time.LocalDateTime;

public class BallResponse {

    private Long id;
    private String matchId;
    private Integer seq;
    private Integer innings;
    private Integer overNumber;
    private Integer ballNumber;
    private Integer runs;
    private Boolean wicket;
    private Integer extras;
    private String batsman;
    private String bowler;
    private String commentary;
    private LocalDateTime createdAt;
    private String extraType;
    private Boolean legalDelivery;

    public BallResponse(
            Long id,
            String matchId,
            Integer seq,
            Integer innings,
            Integer overNumber,
            Integer ballNumber,
            Integer runs,
            Boolean wicket,
            Integer extras,
            String extraType,
            Boolean legalDelivery,
            String batsman,
            String bowler,
            String commentary,
            LocalDateTime createdAt) {

        this.id = id;
        this.matchId = matchId;
        this.seq = seq;
        this.innings = innings;
        this.overNumber = overNumber;
        this.ballNumber = ballNumber;
        this.runs = runs;
        this.wicket = wicket;
        this.extras = extras;
        this.extraType = extraType;
        this.legalDelivery = legalDelivery;
        this.batsman = batsman;
        this.bowler = bowler;
        this.commentary = commentary;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getMatchId() { return matchId; }
    public Integer getSeq() { return seq; }
    public Integer getInnings() { return innings; }
    public Integer getOverNumber() { return overNumber; }
    public Integer getBallNumber() { return ballNumber; }
    public Integer getRuns() { return runs; }
    public Boolean getWicket() { return wicket; }
    public Integer getExtras() { return extras; }
    public String getExtraType() {
        return extraType;
    }

    public Boolean getLegalDelivery() {
        return legalDelivery;
    }
    public String getBatsman() { return batsman; }
    public String getBowler() { return bowler; }
    public String getCommentary() { return commentary; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
