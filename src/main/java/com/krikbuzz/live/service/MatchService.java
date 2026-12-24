
package com.krikbuzz.live.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.live.dto.MatchResponse;
import com.krikbuzz.live.entity.Match;
import com.krikbuzz.live.repository.MatchRepository;

@Service
public class MatchService {

    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    // Get all cricket matches
    @Transactional(readOnly = true)
    public List<MatchResponse> getAllMatches() {

        List<Match> matches = matchRepository.findAll();

        return matches.stream()
                .map(match -> new MatchResponse(
                        match.getId(),
                        match.getTeamA(),
                        match.getTeamB(),
                        match.getVenue(),
                        match.getStatus(),
                        match.getCurrentInnings(),
                        match.getCreatedAt()
                ))
                .toList();
    }
}
