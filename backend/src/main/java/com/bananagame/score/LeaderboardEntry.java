/*
 * Banana Game – LeaderboardEntry.java
 * One row of the leaderboard as JSON: { username, score, correct, playedAt }.
 * These are exactly the fields leaderboard.js shows in the table.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import java.time.Instant;

// Integer (not int) so Hibernate can build it straight from the query results
public record LeaderboardEntry(String username, Integer score, Integer correct, Instant playedAt) {
}
