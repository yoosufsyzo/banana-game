/*
 * Banana Game – Score.java
 * ENTITY: one row in the "scores" table = one finished game.
 * user_id links each score to the player who earned it (a foreign key to users.id).
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import java.time.Instant;

import com.bananagame.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "scores",
       // An index makes "top 10 for MEDIUM" fast, even with thousands of scores
       indexes = @Index(name = "idx_scores_difficulty_score", columnList = "difficulty, score"))
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Difficulty difficulty;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int correct;

    @Column(name = "played_at", nullable = false)
    private Instant playedAt = Instant.now();

    protected Score() {
    }

    public Score(User user, Difficulty difficulty, int score, int correct) {
        this.user = user;
        this.difficulty = difficulty;
        this.score = score;
        this.correct = correct;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Difficulty getDifficulty() { return difficulty; }
    public int getScore() { return score; }
    public int getCorrect() { return correct; }
    public Instant getPlayedAt() { return playedAt; }
}
