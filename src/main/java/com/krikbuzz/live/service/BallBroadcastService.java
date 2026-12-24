
package com.krikbuzz.live.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.websocket.LiveMatchWebSocketHandler;

@Service
public class BallBroadcastService {

	private final BallRepository ballRepository;
	private final MatchRepository matchRepository;
	private final LiveMatchWebSocketHandler webSocketHandler;

	public BallBroadcastService(BallRepository ballRepository, MatchRepository matchRepository,
			LiveMatchWebSocketHandler webSocketHandler) {

		this.ballRepository = ballRepository;
		this.matchRepository = matchRepository;
		this.webSocketHandler = webSocketHandler;
	}

	@Transactional
	public BallResponse saveAndBroadcast(Ball ball) {

		String matchId = ball.getMatch().getId();

		Match match = matchRepository.findById(matchId)
				.orElseThrow(() -> new IllegalArgumentException("Match not found"));

		ball.setMatch(match);

		Ball savedBall = ballRepository.saveAndFlush(ball);

		BallResponse response = new BallResponse(savedBall.getId(), savedBall.getMatch().getId(), savedBall.getSeq(),
				savedBall.getInnings(), savedBall.getOverNumber(), savedBall.getBallNumber(), savedBall.getRuns(),
				savedBall.getWicket(), savedBall.getExtras(), savedBall.getExtraType(), savedBall.getLegalDelivery(),
				savedBall.getBatsman(), savedBall.getBowler(), savedBall.getCommentary(), savedBall.getCreatedAt());

		org.springframework.transaction.support.TransactionSynchronizationManager
				.registerSynchronization(new org.springframework.transaction.support.TransactionSynchronization() {

					@Override
					public void afterCommit() {
						webSocketHandler.broadcastBall(matchId, response);
					}
				});
		return response;
	}
}
