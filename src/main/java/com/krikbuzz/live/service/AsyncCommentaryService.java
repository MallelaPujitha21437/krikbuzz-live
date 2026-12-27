package com.krikbuzz.live.service;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.websocket.LiveMatchWebSocketHandler;

@Service
public class AsyncCommentaryService {

    private static final long COMMENTARY_INTERVAL_MS = 8000;

    private final GroqCommentaryService groqCommentaryService;
    private final BallRepository ballRepository;
    private final LiveMatchWebSocketHandler webSocketHandler;

    private final AtomicLong lastCommentaryRequestAt = new AtomicLong(0);

    public AsyncCommentaryService(
            GroqCommentaryService groqCommentaryService,
            BallRepository ballRepository,
            LiveMatchWebSocketHandler webSocketHandler) {

        this.groqCommentaryService = groqCommentaryService;
        this.ballRepository = ballRepository;
        this.webSocketHandler = webSocketHandler;
    }

    @Async
    @Transactional
    public void generateCommentary(Long ballId) {

        try {
            long now = System.currentTimeMillis();
            long previous = lastCommentaryRequestAt.get();

            if (now - previous < COMMENTARY_INTERVAL_MS
                    || !lastCommentaryRequestAt.compareAndSet(previous, now)) {
                return;
            }

            Ball ball = ballRepository.findById(ballId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Ball not found"));

            String commentary = groqCommentaryService.generateCommentary(
                    ball.getBatsman(),
                    ball.getBowler(),
                    ball.getRuns(),
                    Boolean.TRUE.equals(ball.getWicket()),
                    ball.getExtras()
            );

            if (commentary.length() > 200) {
                commentary = commentary.substring(0, 200);
            }

            ball.setCommentary(commentary);

            Ball savedBall = ballRepository.save(ball);

            BallResponse response = new BallResponse(
                    savedBall.getId(),
                    savedBall.getMatch().getId(),
                    savedBall.getSeq(),
                    savedBall.getInnings(),
                    savedBall.getOverNumber(),
                    savedBall.getBallNumber(),
                    savedBall.getRuns(),
                    savedBall.getWicket(),
                    savedBall.getExtras(),
                    savedBall.getExtraType(),
                    savedBall.getLegalDelivery(),
                    savedBall.getBatsman(),
                    savedBall.getBowler(),
                    savedBall.getCommentary(),
                    savedBall.getCreatedAt()
            );

            webSocketHandler.broadcastCommentary(
                    savedBall.getMatch().getId(),
                    response
            );

        } catch (Exception exception) {
            System.err.println("AI commentary generation failed: "
                    + exception.getMessage());
        }
    }
}
