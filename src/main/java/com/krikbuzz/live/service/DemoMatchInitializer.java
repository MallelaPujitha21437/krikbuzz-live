package com.krikbuzz.live.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.entity.MatchStatus;
import com.krikbuzz.live.repository.MatchRepository;

@Component
public class DemoMatchInitializer implements CommandLineRunner {

    private final MatchRepository matchRepository;

    public DemoMatchInitializer(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    @Override
    public void run(String... args) {

        createMatchIfMissing(
            "demo",
            "India",
            "Australia",
            "Narendra Modi Stadium"
        );

        createMatchIfMissing(
            "demo-t20",
            "India",
            "Australia",
            "Narendra Modi Stadium"
        );
    }

    private void createMatchIfMissing(
            String id, String teamA, String teamB, String venue) {

        if (matchRepository.existsById(id)) {
            System.out.println(id + " already exists.");
            return;
        }

        Match match = new Match();

        match.setId(id);
        match.setTeamA(teamA);
        match.setTeamB(teamB);
        match.setVenue(venue);
        match.setStatus(MatchStatus.LIVE);
        match.setCurrentInnings(1);

        matchRepository.save(match);

        System.out.println(id + " created successfully.");
    }
}