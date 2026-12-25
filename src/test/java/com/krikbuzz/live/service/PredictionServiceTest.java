package com.krikbuzz.live.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.entity.Prediction;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.repository.PredictionRepository;
import com.krikbuzz.live.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {

    @Mock
    private PredictionRepository predictionRepository;

    @Mock
    private BallRepository ballRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PredictionService predictionService;

    private Prediction prediction;

    @BeforeEach
    void setUp() {
        prediction = new Prediction();
        prediction.setBucket("0-5");
        prediction.setSettled(false);
        prediction.setPoints(0);
    }

    private List<Ball> createOver(int runsPerBall) {
        List<Ball> balls = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            Ball ball = new Ball();
            ball.setRuns(runsPerBall);
            ball.setExtras(0);
            ball.setLegalDelivery(true);
            balls.add(ball);
        }

        return balls;
    }

    @Test
    void exactBucketShouldAward10Points() {
        prediction.setBucket("6-10");

        when(ballRepository
                .findByMatchIdAndInningsAndOverNumberOrderBySeqAsc("demo", 1, 0))
                .thenReturn(createOver(1));

        when(predictionRepository
                .findByMatchIdAndInningsAndOverNumber("demo", 1, 0))
                .thenReturn(List.of(prediction));

        predictionService.settleOver("demo", 1, 0);

        assertEquals(10, prediction.getPoints());
        assertTrue(prediction.getSettled());
    }

    @Test
    void adjacentBucketShouldAward3Points() {
        prediction.setBucket("0-5");

        when(ballRepository
                .findByMatchIdAndInningsAndOverNumberOrderBySeqAsc("demo", 1, 0))
                .thenReturn(createOver(1));

        when(predictionRepository
                .findByMatchIdAndInningsAndOverNumber("demo", 1, 0))
                .thenReturn(List.of(prediction));

        predictionService.settleOver("demo", 1, 0);

        assertEquals(3, prediction.getPoints());
        assertTrue(prediction.getSettled());
    }

    @Test
    void twoBucketsAwayShouldAward0Points() {
        prediction.setBucket("0-5");

        when(ballRepository
                .findByMatchIdAndInningsAndOverNumberOrderBySeqAsc("demo", 1, 0))
                .thenReturn(createOver(2));

        when(predictionRepository
                .findByMatchIdAndInningsAndOverNumber("demo", 1, 0))
                .thenReturn(List.of(prediction));

        predictionService.settleOver("demo", 1, 0);

        assertEquals(0, prediction.getPoints());
        assertTrue(prediction.getSettled());
    }

    @Test
    void incompleteOverShouldNotSettlePrediction() {
        List<Ball> balls = createOver(1);
        balls.remove(balls.size() - 1);

        when(ballRepository
                .findByMatchIdAndInningsAndOverNumberOrderBySeqAsc("demo", 1, 0))
                .thenReturn(balls);

        predictionService.settleOver("demo", 1, 0);

        assertEquals(0, prediction.getPoints());
        assertFalse(prediction.getSettled());

        verify(predictionRepository, never())
                .findByMatchIdAndInningsAndOverNumber("demo", 1, 0);
    }
}