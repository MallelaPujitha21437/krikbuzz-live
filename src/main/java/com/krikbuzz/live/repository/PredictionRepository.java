package com.krikbuzz.live.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.krikbuzz.live.entity.Prediction;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    boolean existsByUserIdAndMatchIdAndInningsAndOverNumber(
            Long userId,
            String matchId,
            Integer innings,
            Integer overNumber
    );

    List<Prediction> findByMatchIdAndInningsAndOverNumber(
            String matchId,
            Integer innings,
            Integer overNumber
    );

    List<Prediction> findByMatchIdAndSettledFalse(
            String matchId
    );
    List<Prediction> findByMatchId(String matchId);
}