package com.bananagame.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Step 2 of sign-up: the player sends everything again, plus the 6-digit code from the email.
public record RegisterRequest(
        @NotBlank(message = "Please enter a username.")
        @Pattern(regexp = "^[A-Za-z0-9_]{3,20}$",
                 message = "Username must be 3–20 characters: letters, numbers or _.")
        String username,

        @NotBlank(message = "Please enter your email.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 255, message = "Email is too long.")
        String email,

        @NotBlank(message = "Please enter a password.")
        @Size(min = 8, max = 72, message = "Password must be 8–72 characters.")
        String password,

        @NotBlank(message = "Please enter the 6-digit code from your email.")
        @Pattern(regexp = "^[0-9]{6}$", message = "Please enter the 6-digit code from your email.")
        String code
) {
}
