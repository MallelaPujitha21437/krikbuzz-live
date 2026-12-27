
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

        if (matchRepository.existsById("demo")) {
            System.out.println("Demo match already exists.");
            return;
        }

        Match match = new Match();

        match.setId("demo");
        match.setTeamA("India");
        match.setTeamB("Australia");
        match.setVenue("Narendra Modi Stadium");
        match.setStatus(MatchStatus.LIVE);
        match.setCurrentInnings(1);

        matchRepository.save(match);

        System.out.println("Demo match created successfully.");
    }
}
