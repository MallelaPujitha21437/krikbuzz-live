
package com.krikbuzz.live.websocket;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import tools.jackson.databind.ObjectMapper;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.service.BallService;

@Component
public class LiveMatchWebSocketHandler extends TextWebSocketHandler {

	private final BallService ballService;
	private final ObjectMapper objectMapper;

	private final ConcurrentHashMap<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

	public LiveMatchWebSocketHandler(BallService ballService, ObjectMapper objectMapper) {

		this.ballService = ballService;
		this.objectMapper = objectMapper;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {

		var queryParams = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();

		String matchId = queryParams.getFirst("matchId");
		String sinceValue = queryParams.getFirst("since");

		if (matchId == null || matchId.isBlank()) {
			session.close(CloseStatus.BAD_DATA);
			return;
		}

		int since;

		try {
			since = sinceValue == null ? 0 : Integer.parseInt(sinceValue);

			if (since < 0) {
				session.close(CloseStatus.BAD_DATA);
				return;
			}

		} catch (NumberFormatException exception) {
			session.close(CloseStatus.BAD_DATA);
			return;
		}

		try {
			// Register and replay while holding the session lock.
			synchronized (session) {

				sessions.computeIfAbsent(matchId, key -> ConcurrentHashMap.newKeySet()).add(session);

				session.getAttributes().put("matchId", matchId);

				List<BallResponse> missedBalls = ballService.getBallsAfterSequence(matchId, since);

				for (BallResponse ball : missedBalls) {
					sendBall(session, ball);
				}
			}

		} catch (Exception exception) {

			session.close(CloseStatus.SERVER_ERROR);

		}
	}

	public void broadcastBall(String matchId, BallResponse ball) {

		Set<WebSocketSession> matchSessions = sessions.get(matchId);

		if (matchSessions == null) {
			return;
		}

		for (WebSocketSession session : matchSessions) {

			if (session.isOpen()) {
				try {
					// Wait until replay finishes before sending live updates.
					sendBall(session, ball);

				} catch (IOException exception) {

					try {
						session.close();
					} catch (IOException ignored) {
						// Session cleanup happens on connection close.
					}
				}
			}
		}
	}

	public void broadcastCommentary(String matchId, BallResponse ball) {

		Set<WebSocketSession> matchSessions = sessions.get(matchId);

		if (matchSessions == null) {
			return;
		}

		for (WebSocketSession session : matchSessions) {

			if (session.isOpen()) {
				try {
					sendCommentary(session, ball);

				} catch (IOException exception) {

					try {
						session.close();
					} catch (IOException ignored) {
						// Session cleanup happens on connection close.
					}
				}
			}
		}
	}

	private void sendCommentary(WebSocketSession session, BallResponse ball) throws IOException {

		var message = Map.of("type", "commentary", "seq", ball.getSeq(), "data", ball);

		String json = objectMapper.writeValueAsString(message);

		synchronized (session) {

			if (session.isOpen()) {
				session.sendMessage(new TextMessage(json));
			}
		}
	}

	private void sendBall(WebSocketSession session, BallResponse ball) throws IOException {

		var message = Map.of("type", "ball", "seq", ball.getSeq(), "data", ball);

		String json = objectMapper.writeValueAsString(message);

		synchronized (session) {

			if (session.isOpen()) {
				session.sendMessage(new TextMessage(json));
			}
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {

		Object matchId = session.getAttributes().get("matchId");

		if (matchId != null) {

			Set<WebSocketSession> matchSessions = sessions.get(matchId.toString());

			if (matchSessions != null) {

				matchSessions.remove(session);

				if (matchSessions.isEmpty()) {
					sessions.remove(matchId.toString(), matchSessions);
				}
			}
		}
	}
}
