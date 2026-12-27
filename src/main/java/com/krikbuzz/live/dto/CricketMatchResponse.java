package com.krikbuzz.live.dto;

import java.util.List;

public record CricketMatchResponse(
        String id,
        String name,
        String matchType,
        String status,
        String venue,
        String date,
        List<String> teams,
        List<InningsScore> scores,
        boolean matchStarted,
        boolean matchEnded
) {
    public record InningsScore(
            String inning,
            int runs,
            int wickets,
            double overs
    ) {
    }
}