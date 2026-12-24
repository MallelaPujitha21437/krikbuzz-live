
package com.krikbuzz.live.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "balls", uniqueConstraints = {
		@UniqueConstraint(name = "uk_match_sequence", columnNames = { "match_id", "seq" }) })
public class Ball {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "match_id", nullable = false)
	private Match match;

	@Column(nullable = false)
	private Integer seq;

	@Column(nullable = false)
	private Integer innings;

	@Column(nullable = false)
	private Integer overNumber;

	@Column(nullable = false)
	private Integer ballNumber;

	@Column(nullable = false)
	private Integer runs;

	@Column(nullable = false)
	private Boolean wicket = false;

	@Column(nullable = false)
	private Integer extras = 0;

	@Column(length = 100)
	private String batsman;

	@Column(length = 100)
	private String bowler;

	@Column(length = 200)
	private String commentary;

	@Column(length = 20)
	private String extraType;

	@Column(nullable = false)
	private Boolean legalDelivery = true;

	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Match getMatch() {
		return match;
	}

	public void setMatch(Match match) {
		this.match = match;
	}

	public Integer getSeq() {
		return seq;
	}

	public void setSeq(Integer seq) {
		this.seq = seq;
	}

	public Integer getInnings() {
		return innings;
	}

	public void setInnings(Integer innings) {
		this.innings = innings;
	}

	public Integer getOverNumber() {
		return overNumber;
	}

	public void setOverNumber(Integer overNumber) {
		this.overNumber = overNumber;
	}

	public Integer getBallNumber() {
		return ballNumber;
	}

	public void setBallNumber(Integer ballNumber) {
		this.ballNumber = ballNumber;
	}

	public Integer getRuns() {
		return runs;
	}

	public void setRuns(Integer runs) {
		this.runs = runs;
	}

	public Boolean getWicket() {
		return wicket;
	}

	public void setWicket(Boolean wicket) {
		this.wicket = wicket;
	}

	public Integer getExtras() {
		return extras;
	}

	public void setExtras(Integer extras) {
		this.extras = extras;
	}

	public String getBatsman() {
		return batsman;
	}

	public void setBatsman(String batsman) {
		this.batsman = batsman;
	}

	public String getBowler() {
		return bowler;
	}

	public void setBowler(String bowler) {
		this.bowler = bowler;
	}

	public String getCommentary() {
		return commentary;
	}

	public void setCommentary(String commentary) {
		this.commentary = commentary;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getExtraType() {
		return extraType;
	}

	public void setExtraType(String extraType) {
		this.extraType = extraType;
	}

	public Boolean getLegalDelivery() {
		return legalDelivery;
	}

	public void setLegalDelivery(Boolean legalDelivery) {
		this.legalDelivery = legalDelivery;
	}
}
