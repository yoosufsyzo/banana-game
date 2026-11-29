/*
 * Banana Game – AdminController.java
 * ADMIN PAGES: only players with role ADMIN can use these addresses.
 *   GET /api/admin/users   list all players (username and role; no passwords)
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.admin;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bananagame.auth.SessionService;
import com.bananagame.user.UserRepository;
import com.bananagame.user.UserResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final SessionService sessionService;
    private final UserRepository users;

    public AdminController(SessionService sessionService, UserRepository users) {
        this.sessionService = sessionService;
        this.users = users;
    }

    @GetMapping("/users")
    public List<UserResponse> listUsers(HttpServletRequest request) {
        sessionService.requireAdmin(request); // 401 or 403 if not an admin
        return users.findAll().stream().map(UserResponse::from).toList();
    }
}
