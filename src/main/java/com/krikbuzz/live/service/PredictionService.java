package com.krikbuzz.live.service;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import com.krikbuzz.live.dto.LeaderboardEntry;

import com.krikbuzz.live.entity.Ball;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.PredictionRequest;
import com.krikbuzz.live.dto.PredictionResponse;
import com.krikbuzz.live.entity.AppUser;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.entity.Prediction;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.repository.PredictionRepository;
import com.krikbuzz.live.repository.UserRepository;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    public PredictionService(
            PredictionRepository predictionRepository,
            BallRepository ballRepository,
            MatchRepository matchRepository,
            UserRepository userRepository) {

        this.predictionRepository = predictionRepository;
        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PredictionResponse createPrediction(
            String email,
            String matchId,
            PredictionRequest request) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"));

        if (ballRepository.existsByMatchIdAndInningsAndOverNumber(
                matchId, request.getInnings(), request.getOver())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Predictions are locked because this over has started");
        }

        if (predictionRepository.existsByUserIdAndMatchIdAndInningsAndOverNumber(
                user.getId(), matchId, request.getInnings(), request.getOver())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already predicted for this over");
        }

        Prediction prediction = new Prediction();
        prediction.setUser(user);
        prediction.setMatch(match);
        prediction.setInnings(request.getInnings());
        prediction.setOverNumber(request.getOver());
        prediction.setBucket(request.getBucket());

        Prediction saved = predictionRepository.save(prediction);

        return new PredictionResponse(
                saved.getId(),
                matchId,
                saved.getInnings(),
                saved.getOverNumber(),
                saved.getBucket(),
                saved.getPoints(),
                saved.getSettled()
        );
    }
    @Transactional
    public void settleOver(String matchId, Integer innings, Integer overNumber) {

        List<Ball> balls =
                ballRepository.findByMatchIdAndInningsAndOverNumberOrderBySeqAsc(
                        matchId, innings, overNumber);

        // An over is complete after six legal deliveries.
        long legalBalls = balls.stream()
                .filter(ball -> Boolean.TRUE.equals(ball.getLegalDelivery()))
                .count();

        if (legalBalls < 6) {
            return;
        }

        // Calculate total runs, including extras.
        int totalRuns = balls.stream()
                .mapToInt(ball -> ball.getRuns() + ball.getExtras())
                .sum();

        String actualBucket;

        if (totalRuns <= 5) {
            actualBucket = "0-5";
        } else if (totalRuns <= 10) {
            actualBucket = "6-10";
        } else {
            actualBucket = "11+";
        }

        List<Prediction> predictions =
                predictionRepository.findByMatchIdAndInningsAndOverNumber(
                        matchId, innings, overNumber);

        for (Prediction prediction : predictions) {

            if (Boolean.TRUE.equals(prediction.getSettled())) {
                continue;
            }

            int predictedIndex = getBucketIndex(prediction.getBucket());
            int actualIndex = getBucketIndex(actualBucket);

            int points;

            if (predictedIndex == actualIndex) {
                points = 10;
            } else if (Math.abs(predictedIndex - actualIndex) == 1) {
                points = 3;
            } else {
                points = 0;
            }

            prediction.setPoints(points);
            prediction.setSettled(true);
        }

        predictionRepository.saveAll(predictions);
    }

    private int getBucketIndex(String bucket) {

        return switch (bucket) {
            case "0-5" -> 0;
            case "6-10" -> 1;
            case "11+" -> 2;
            default -> throw new IllegalArgumentException("Invalid prediction bucket");
        };
    }
    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard(String matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found");
        }

        List<Prediction> predictions =
                predictionRepository.findByMatchId(matchId);

        Map<Long, Integer> totals = new HashMap<>();
        Map<Long, AppUser> users = new HashMap<>();

        for (Prediction prediction : predictions) {

            AppUser user = prediction.getUser();

            users.put(user.getId(), user);

            totals.merge(
                    user.getId(),
                    prediction.getPoints(),
                    Integer::sum
            );
        }

        List<AppUser> sortedUsers = users.values().stream()
                .sorted(
                        Comparator.comparing(
                                (AppUser user) -> totals.get(user.getId())
                        ).reversed()
                        .thenComparing(AppUser::getName,
                                String.CASE_INSENSITIVE_ORDER)
                )
                .toList();

        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        for (int i = 0; i < sortedUsers.size(); i++) {

            AppUser user = sortedUsers.get(i);

            leaderboard.add(new LeaderboardEntry(
                    i + 1,
                    user.getId(),
                    user.getName(),
                    totals.get(user.getId())
            ));
        }

        return leaderboard;
    }
}