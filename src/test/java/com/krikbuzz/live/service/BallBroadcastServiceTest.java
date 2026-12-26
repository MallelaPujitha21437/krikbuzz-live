
package com.krikbuzz.live.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.websocket.LiveMatchWebSocketHandler;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.test.util.ReflectionTestUtils;

class BallBroadcastServiceTest {

	private BallRepository ballRepository;
	private MatchRepository matchRepository;
	private LiveMatchWebSocketHandler webSocketHandler;
	private AsyncCommentaryService asyncCommentaryService;
	private BallBroadcastService service;

	@BeforeEach
	void setUp() {

		ballRepository = mock(BallRepository.class);
		matchRepository = mock(MatchRepository.class);
		webSocketHandler = mock(LiveMatchWebSocketHandler.class);
		asyncCommentaryService = mock(AsyncCommentaryService.class);

		service = new BallBroadcastService(ballRepository, matchRepository, webSocketHandler, asyncCommentaryService);
	}

	@Test
	void shouldSaveBallAndBroadcastAfterCommit() {

		Match match = new Match();
		match.setId("demo");

		Ball ball = new Ball();
		ball.setMatch(match);
		ball.setSeq(6);
		ball.setInnings(1);
		ball.setOverNumber(0);
		ball.setBallNumber(6);
		ball.setRuns(2);
		ball.setWicket(false);
		ball.setExtras(0);
		ball.setLegalDelivery(true);

		when(matchRepository.findById("demo")).thenReturn(java.util.Optional.of(match));

		when(ballRepository.saveAndFlush(any(Ball.class))).thenAnswer(invocation -> {
			Ball savedBall = invocation.getArgument(0);
			ReflectionTestUtils.setField(savedBall, "id", 123L);
			return savedBall;
		});

		TransactionSynchronizationManager.initSynchronization();

		try {

			BallResponse response = service.saveAndBroadcast(ball);

			assertEquals(6, response.getSeq());

			verify(ballRepository).saveAndFlush(ball);

			verify(webSocketHandler, never()).broadcastBall(any(), any());

			verify(asyncCommentaryService, never()).generateCommentary(any());

			for (TransactionSynchronization synchronization : TransactionSynchronizationManager.getSynchronizations()) {

				synchronization.afterCommit();
			}

			verify(webSocketHandler).broadcastBall("demo", response);

			verify(asyncCommentaryService).generateCommentary(123L);

		} finally {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}
}
