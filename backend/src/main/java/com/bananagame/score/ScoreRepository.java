package com.bananagame.score;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bananagame.user.User;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    @Query("""
            SELECT new com.bananagame.score.LeaderboardEntry(u.username, s.score, s.correct, s.playedAt)
            FROM Score s JOIN s.user u
            WHERE s.difficulty = :difficulty
            ORDER BY s.score DESC, s.playedAt ASC
            """)
    List<LeaderboardEntry> findLeaderboard(@Param("difficulty") Difficulty difficulty, Pageable page);

    // Admin page: how many games and what the best score is for one player
    long countByUser(User user);

    @Query("SELECT COALESCE(MAX(s.score), 0) FROM Score s WHERE s.user = :user")
    int bestScore(@Param("user") User user);

    // Admin page: remove a player's scores before the player is deleted
    void deleteByUser(User user);
}
