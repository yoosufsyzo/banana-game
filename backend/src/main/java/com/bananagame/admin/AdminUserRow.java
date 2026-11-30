package com.bananagame.admin;

// One line of the admin page: a player with their role and game statistics
public record AdminUserRow(Long id, String username, String role, long games, int bestScore) {
}
