/*
 * Banana Game – ScoreRepository.java
 * REPOSITORY: reads and writes the "scores" table.
 *
 * findLeaderboard is written in JPQL (like SQL, but uses the Java class names).
 * It joins each score to its user to get the username, sorts by score (highest first;
 * if equal, the earlier game wins) and returns ready-made LeaderboardEntry objects.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    @Query("""
            SELECT new com.bananagame.score.LeaderboardEntry(u.username, s.score, s.correct, s.playedAt)
            FROM Score s JOIN s.user u
            WHERE s.difficulty = :difficulty
            ORDER BY s.score DESC, s.playedAt ASC
            """)
    List<LeaderboardEntry> findLeaderboard(@Param("difficulty") Difficulty difficulty, Pageable page);
}
