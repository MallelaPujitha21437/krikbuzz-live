package com.krikbuzz.live.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.entity.MatchStatus;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;

@Service
public class DemoMatchSimulator {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final BallBroadcastService ballBroadcastService;
    private final PredictionService predictionService;

    @Value("${app.simulator.enabled:false}")
    private boolean simulatorEnabled;

    public DemoMatchSimulator(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            BallBroadcastService ballBroadcastService,
            PredictionService predictionService) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.ballBroadcastService = ballBroadcastService;
        this.predictionService = predictionService;
    }

    @Scheduled(fixedDelay = 3000)
    public void simulateDemoMatch() {

        if (!simulatorEnabled) {
            return;
        }

        try {
            simulateNextBall("demo-t20");
        } catch (Exception exception) {
            System.err.println("Simulator error: " + exception.getMessage());
        }
    }

    public synchronized BallResponse simulateNextBall(String matchId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"));

        if (match.getStatus() != MatchStatus.LIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Match is not live");
        }

        int innings = match.getCurrentInnings();

        List<Ball> inningsBalls =
                ballRepository.findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, innings);

        int currentRuns = inningsBalls.stream()
                .mapToInt(b -> value(b.getRuns()) + value(b.getExtras()))
                .sum();

        int wickets = (int) inningsBalls.stream()
                .filter(b -> Boolean.TRUE.equals(b.getWicket()))
                .count();

        int legalBalls = (int) inningsBalls.stream()
                .filter(b -> Boolean.TRUE.equals(b.getLegalDelivery()))
                .count();

        int firstInningsRuns = 0;

        if (innings == 2) {
            firstInningsRuns = ballRepository
                    .findByMatchIdAndInningsOrderBySeqAsc(matchId, 1)
                    .stream()
                    .mapToInt(b -> value(b.getRuns()) + value(b.getExtras()))
                    .sum();
        }

        // Check whether the current innings has already ended.
        if (legalBalls >= 120 || wickets >= 10
                || (innings == 2 && currentRuns > firstInningsRuns)) {

            finishOrChangeInnings(match, innings);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Innings ended. Match state updated.");
        }

        Ball lastBall = ballRepository.findTopByMatchIdOrderBySeqDesc(matchId);

        int seq = lastBall == null ? 1 : lastBall.getSeq() + 1;

        int overNumber = legalBalls / 6;
        int ballNumber = (legalBalls % 6) + 1;

        Ball ball = new Ball();

        ball.setMatch(match);
        ball.setSeq(seq);
        ball.setInnings(innings);
        ball.setOverNumber(overNumber);
        ball.setBallNumber(ballNumber);

        if (innings == 1) {
            ball.setBatsman("Indian Batter");
            ball.setBowler("Australian Bowler");
        } else {
            ball.setBatsman("Australian Batter");
            ball.setBowler("Indian Bowler");
        }

        ball.setRuns(0);
        ball.setExtras(0);
        ball.setWicket(false);
        ball.setLegalDelivery(true);

        int outcome = ThreadLocalRandom.current().nextInt(100);

        if (outcome < 4) {

            ball.setExtras(1);
            ball.setExtraType("WIDE");
            ball.setLegalDelivery(false);

        } else if (outcome < 7) {

            ball.setExtras(1);
            ball.setExtraType("NO_BALL");
            ball.setLegalDelivery(false);

        } else {

            int[] possibleRuns = {
                0, 0, 0, 1, 1, 1, 2, 2, 3, 4, 4, 6
            };

            int runs = possibleRuns[
                    ThreadLocalRandom.current().nextInt(possibleRuns.length)];

            boolean wicket =
                    wickets < 10 &&
                    ThreadLocalRandom.current().nextInt(100) < 3;

            ball.setRuns(wicket ? 0 : runs);
            ball.setWicket(wicket);
        }

        ball.setCommentary("Delivery recorded. AI commentary pending.");

        BallResponse response = ballBroadcastService.saveAndBroadcast(ball);

        predictionService.settleOver(matchId, innings, overNumber);

        // Recalculate the innings after saving this delivery.
        List<Ball> updatedBalls =
                ballRepository.findByMatchIdAndInningsOrderBySeqAsc(
                        matchId, innings);

        int updatedRuns = updatedBalls.stream()
                .mapToInt(b -> value(b.getRuns()) + value(b.getExtras()))
                .sum();

        int updatedWickets = (int) updatedBalls.stream()
                .filter(b -> Boolean.TRUE.equals(b.getWicket()))
                .count();

        int updatedLegalBalls = (int) updatedBalls.stream()
                .filter(b -> Boolean.TRUE.equals(b.getLegalDelivery()))
                .count();

        boolean inningsEnded =
                updatedLegalBalls >= 120 || updatedWickets >= 10;

        boolean chaseWon =
                innings == 2 && updatedRuns > firstInningsRuns;

        if (inningsEnded || chaseWon) {
            finishOrChangeInnings(match, innings);
        }

        System.out.println(
                "Simulated: " + matchId +
                ", innings=" + innings +
                ", over=" + overNumber +
                ", ball=" + ballNumber);

        return response;
    }

    private void finishOrChangeInnings(Match match, int innings) {

        if (innings == 1) {
            match.setCurrentInnings(2);
            matchRepository.save(match);
            System.out.println("First innings completed. Second innings started.");
        } else {
            match.setStatus(MatchStatus.COMPLETED);
            matchRepository.save(match);
            System.out.println("T20 match completed.");
        }
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }
}