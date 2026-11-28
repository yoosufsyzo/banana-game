/*
 * Banana Game – ScoreService.java
 * SERVICE: the rules for saving scores and building the leaderboard.
 *
 * The server never simply trusts the browser. It checks the score is POSSIBLE:
 *  - you can't answer more puzzles correctly than the level has
 *  - the score must equal correct answers × points for that level
 * So someone typing a fake score of 99999 into the browser console gets rejected.
 *
 * Limitation (good to discuss): the Banana API sends the answer to the browser, so a player
 * could still read it in the console. Fully stopping that would mean the server fetches the
 * puzzle, keeps the answer, and checks each answer itself.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bananagame.common.ApiException;
import com.bananagame.user.User;

@Service
public class ScoreService {

    private static final int LEADERBOARD_SIZE = 10;

    private final ScoreRepository scores;

    public ScoreService(ScoreRepository scores) {
        this.scores = scores;
    }

    @Transactional
    public Score save(User user, SaveScoreRequest request) {
        Difficulty level = request.difficulty();

        if (request.correct() > level.getPuzzles()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That's more correct answers than the level has.");
        }
        if (request.score() != request.correct() * level.getPointsPerAnswer()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That score doesn't match the number of correct answers.");
        }

        return scores.save(new Score(user, level, request.score(), request.correct()));
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> leaderboard(Difficulty difficulty) {
        return scores.findLeaderboard(difficulty, PageRequest.of(0, LEADERBOARD_SIZE));
    }
}
