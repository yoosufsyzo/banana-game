package com.bananagame.user;

// What the frontend is allowed to see about a player. No password, no hash.
public record UserResponse(Long id, String username, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole().name());
    }
}
