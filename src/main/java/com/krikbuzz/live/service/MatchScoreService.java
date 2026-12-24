package com.krikbuzz.live.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.MatchScoreResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;

@Service
public class MatchScoreService {

	private final BallRepository ballRepository;
	private final MatchRepository matchRepository;

	public MatchScoreService(BallRepository ballRepository, MatchRepository matchRepository) {
		this.ballRepository = ballRepository;
		this.matchRepository = matchRepository;
	}

	public MatchScoreResponse getMatchScore(String matchId, Integer innings) {

		boolean matchExists = matchRepository.existsById(matchId);

		if (!matchRepository.existsById(matchId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
		}

		List<Ball> balls = ballRepository.findByMatchIdAndInningsOrderBySeqAsc(matchId, innings);

		int totalRuns = 0;
		int wickets = 0;
		int legalBalls = 0;

		for (Ball ball : balls) {

			totalRuns += ball.getRuns() + ball.getExtras();

			if (Boolean.TRUE.equals(ball.getWicket())) {
				wickets++;
			}

			if (Boolean.TRUE.equals(ball.getLegalDelivery())) {
				legalBalls++;
			}
		}

		String overs = (legalBalls / 6) + "." + (legalBalls % 6);

		return new MatchScoreResponse(matchId, innings, totalRuns, wickets, legalBalls, overs);
	}
}