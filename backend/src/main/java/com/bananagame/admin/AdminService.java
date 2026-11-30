/*
 * Banana Game – AdminService.java
 * The rules for the admin page: list players, change roles, delete players.
 * The controller has already checked that the caller is an admin.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.admin;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bananagame.common.ApiException;
import com.bananagame.score.ScoreRepository;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;
import com.bananagame.user.UserRole;

@Service
public class AdminService {

    private final UserRepository users;
    private final ScoreRepository scores;

    public AdminService(UserRepository users, ScoreRepository scores) {
        this.users = users;
        this.scores = scores;
    }

    @Transactional(readOnly = true)
    public List<AdminUserRow> listUsers() {
        return users.findAll().stream()
                .map(u -> new AdminUserRow(u.getId(), u.getUsername(), u.getRole().name(),
                        scores.countByUser(u), scores.bestScore(u)))
                .toList();
    }

    @Transactional
    public void deleteUser(User admin, Long id) {
        if (admin.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't delete your own account.");
        }
        User target = findPlayer(id);
        scores.deleteByUser(target); // scores point to the player, so remove them first
        users.delete(target);
    }

    @Transactional
    public void changeRole(User admin, Long id, UserRole role) {
        if (admin.getId().equals(id) && role != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't remove your own admin role.");
        }
        User target = findPlayer(id);
        target.setRole(role);
        users.save(target);
    }

    private User findPlayer(Long id) {
        return users.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "That player does not exist."));
    }
}
