
package com.krikbuzz.live.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.krikbuzz.live.entity.Match;

public interface MatchRepository extends JpaRepository<Match, String> {

}
