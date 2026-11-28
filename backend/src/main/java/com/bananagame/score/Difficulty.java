/*
 * Banana Game – Difficulty.java
 * The three levels, with the same points and number of puzzles as the frontend's config.js.
 * The server uses them to check that a score is possible (see ScoreService).
 *
 * Note: these numbers are written in two places (here and config.js). If you change a level,
 * change both. A future improvement would be a GET /api/levels address so the frontend
 * loads the levels from here instead.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

public enum Difficulty {
    EASY(10, 10),
    MEDIUM(20, 10),
    HARD(30, 10);

    private final int pointsPerAnswer;
    private final int puzzles;

    Difficulty(int pointsPerAnswer, int puzzles) {
        this.pointsPerAnswer = pointsPerAnswer;
        this.puzzles = puzzles;
    }

    public int getPointsPerAnswer() { return pointsPerAnswer; }
    public int getPuzzles() { return puzzles; }
}
