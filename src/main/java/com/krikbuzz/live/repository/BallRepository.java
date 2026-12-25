package com.krikbuzz.live.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.krikbuzz.live.entity.Ball;

public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
            String matchId, Integer seq);

    List<Ball> findByMatchIdOrderBySeqAsc(String matchId);

    Ball findTopByMatchIdOrderBySeqDesc(String matchId);

    List<Ball> findByMatchIdAndInningsOrderBySeqAsc(
            String matchId, Integer innings);

    boolean existsByMatchIdAndInningsAndOverNumber(
            String matchId,
            Integer innings,
            Integer overNumber
    );
    List<Ball> findByMatchIdAndInningsAndOverNumberOrderBySeqAsc(
            String matchId,
            Integer innings,
            Integer overNumber
    );
}