package com.bananagame.admin;

import com.bananagame.user.UserRole;

import jakarta.validation.constraints.NotNull;

public record RoleRequest(
        @NotNull(message = "Please choose a role.")
        UserRole role
) {
}
