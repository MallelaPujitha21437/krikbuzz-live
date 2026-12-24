
package com.krikbuzz.live.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;

@Service
public class BallService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;

    public BallService(
            BallRepository ballRepository,
            MatchRepository matchRepository) {
        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
    }

    // Get ball history after a particular sequence number
    @Transactional(readOnly = true)
    public List<BallResponse> getBallsAfterSequence(
            String matchId,
            Integer since) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Match not found");
        }

        List<Ball> balls =
                ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                        matchId,
                        since
                );

        return balls.stream()
                .map(ball -> new BallResponse(
                        ball.getId(),
                        ball.getMatch().getId(),
                        ball.getSeq(),
                        ball.getInnings(),
                        ball.getOverNumber(),
                        ball.getBallNumber(),
                        ball.getRuns(),
                        ball.getWicket(),
                        ball.getExtras(),
                        ball.getExtraType(),
                        ball.getLegalDelivery(),
                        ball.getBatsman(),
                        ball.getBowler(),
                        ball.getCommentary(),
                        ball.getCreatedAt()
                ))
                .toList();
    }
}
