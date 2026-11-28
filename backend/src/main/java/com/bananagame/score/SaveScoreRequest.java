/*
 * Banana Game – SaveScoreRequest.java
 * The JSON the browser sends at game over: { difficulty, score, correct }.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SaveScoreRequest(
        @NotNull(message = "Difficulty is missing.") Difficulty difficulty,
        @Min(value = 0, message = "Score can't be negative.") int score,
        @Min(value = 0, message = "Correct answers can't be negative.") int correct
) {
}
