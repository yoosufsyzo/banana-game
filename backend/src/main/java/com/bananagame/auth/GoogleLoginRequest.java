package com.bananagame.auth;

import jakarta.validation.constraints.NotBlank;

// The "credential" is the ID token Google gives the browser after the player picks an account.
public record GoogleLoginRequest(
        @NotBlank(message = "Google sign-in did not finish. Please try again.")
        String credential
) {
}
