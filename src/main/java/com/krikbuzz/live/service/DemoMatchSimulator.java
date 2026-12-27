package com.krikbuzz.live.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;

import com.krikbuzz.live.entity.Ball;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.MatchRepository;
import com.krikbuzz.live.dto.BallResponse;

@Service
public class DemoMatchSimulator {

	private final BallRepository ballRepository;
	private final MatchRepository matchRepository;
	private final BallBroadcastService ballBroadcastService;
	private final PredictionService predictionService;
	@Value("${app.simulator.enabled:false}")
	private boolean simulatorEnabled;

	public DemoMatchSimulator(BallRepository ballRepository, MatchRepository matchRepository,
			BallBroadcastService ballBroadcastService, PredictionService predictionService) {

		this.ballRepository = ballRepository;
		this.matchRepository = matchRepository;
		this.ballBroadcastService = ballBroadcastService;
		this.predictionService = predictionService;
	}

	// Automatically generate a delivery every 3 seconds.
	@Scheduled(fixedDelay = 3000)
	public void simulateDemoMatch() {

		if (!simulatorEnabled) {
			return;
		}

		try {
			simulateNextBall("demo");
		} catch (Exception exception) {
			System.err.println("Demo simulator error: " + exception.getMessage());
		}
	}

	// Generate and save the next delivery.
	public synchronized BallResponse simulateNextBall(String matchId) {

		Match match = matchRepository.findById(matchId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));

		if (match.getStatus() == null || !match.getStatus().name().equals("LIVE")) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Match is not live");
		}

		Ball lastBall = ballRepository.findTopByMatchIdOrderBySeqDesc(matchId);

		int seq = lastBall == null ? 1 : lastBall.getSeq() + 1;
		int innings = match.getCurrentInnings();

		int overNumber = 0;
		int legalBallCount = 0;

		// Continue from the last saved delivery.
		if (lastBall != null && lastBall.getInnings().equals(innings)) {

			overNumber = lastBall.getOverNumber();

			List<Ball> overBalls = ballRepository.findByMatchIdAndInningsAndOverNumberOrderBySeqAsc(matchId, innings,
					overNumber);

			legalBallCount = (int) overBalls.stream().filter(ball -> Boolean.TRUE.equals(ball.getLegalDelivery()))
					.count();

			// Start the next over after six legal deliveries.
			if (legalBallCount >= 6) {
				overNumber++;
				legalBallCount = 0;
			}
		}

		Ball ball = new Ball();

		ball.setMatch(match);
		ball.setSeq(seq);
		ball.setInnings(innings);
		ball.setOverNumber(overNumber);
		ball.setBallNumber(legalBallCount + 1);

		ball.setBatsman("Indian Batter");
		ball.setBowler("Australian Bowler");

		ball.setRuns(0);
		ball.setExtras(0);
		ball.setWicket(false);
		ball.setLegalDelivery(true);

		// Generate a random cricket delivery.
		int outcome = ThreadLocalRandom.current().nextInt(100);

		if (outcome < 4) {

			// Wide: does not count as a legal delivery.
			ball.setExtras(1);
			ball.setExtraType("WIDE");
			ball.setLegalDelivery(false);

		} else if (outcome < 7) {

			// No-ball: does not count as a legal delivery.
			ball.setExtras(1);
			ball.setExtraType("NO_BALL");
			ball.setLegalDelivery(false);

		} else {

			int[] possibleRuns = { 0, 0, 0, 1, 1, 1, 2, 2, 3, 4, 4, 6 };

			int runs = possibleRuns[ThreadLocalRandom.current().nextInt(possibleRuns.length)];

			boolean wicket = ThreadLocalRandom.current().nextInt(100) < 3;

			ball.setRuns(wicket ? 0 : runs);
			ball.setWicket(wicket);
		}

		ball.setCommentary("Delivery recorded. AI commentary pending.");

		// Save, broadcast through WebSocket and trigger AI commentary.
		BallResponse response = ballBroadcastService.saveAndBroadcast(ball);

		// The service settles predictions once six legal balls are saved.
		predictionService.settleOver(matchId, innings, overNumber);

		System.out.println("Simulated ball: match=" + matchId + ", innings=" + innings + ", over=" + overNumber
				+ ", ball=" + (legalBallCount + 1) + ", seq=" + seq);

		return response;
	}
}