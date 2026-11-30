/*
 * Banana Game – AdminController.java
 * ADMIN PAGES: only players with role ADMIN can use these addresses.
 *   GET    /api/admin/users              list all players with their games and best score
 *   PATCH  /api/admin/users/{id}/role    make a player an admin, or a normal player
 *   DELETE /api/admin/users/{id}         delete a player and their scores
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.admin;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bananagame.auth.SessionService;
import com.bananagame.user.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final SessionService sessionService;
    private final AdminService adminService;

    public AdminController(SessionService sessionService, AdminService adminService) {
        this.sessionService = sessionService;
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<AdminUserRow> listUsers(HttpServletRequest request) {
        sessionService.requireAdmin(request); // 401 or 403 if not an admin
        return adminService.listUsers();
    }

    @PatchMapping("/users/{id}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest body,
                           HttpServletRequest request) {
        User admin = sessionService.requireAdmin(request);
        adminService.changeRole(admin, id, body.role());
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id, HttpServletRequest request) {
        User admin = sessionService.requireAdmin(request);
        adminService.deleteUser(admin, id);
    }
}
