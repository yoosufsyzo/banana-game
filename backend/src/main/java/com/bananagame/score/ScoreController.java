/*
 * Banana Game – ScoreController.java
 * CONTROLLER: the web addresses for scores.
 *
 *   POST /api/scores                        save a finished game (must be logged in)
 *   GET  /api/leaderboard?difficulty=EASY   top 10 for a level (anyone can see it)
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.score;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bananagame.auth.SessionService;
import com.bananagame.user.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ScoreController {

    private final ScoreService scoreService;
    private final SessionService sessionService;

    public ScoreController(ScoreService scoreService, SessionService sessionService) {
        this.scoreService = scoreService;
        this.sessionService = sessionService;
    }

    @PostMapping("/scores")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> save(@Valid @RequestBody SaveScoreRequest body, HttpServletRequest request) {
        User user = sessionService.requireUser(request); // 401 if not logged in
        Score saved = scoreService.save(user, body);
        return Map.of("saved", true, "id", saved.getId());
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard(@RequestParam Difficulty difficulty) {
        return scoreService.leaderboard(difficulty);
    }
}
