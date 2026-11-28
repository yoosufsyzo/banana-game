/*
 * Banana Game – RegisterRequest.java
 * The JSON the browser sends to create an account: { username, email, password }.
 * The checks below run on the SERVER. The browser checks too (auth.js), but anyone can
 * change browser code, so the server must never trust it.
 *
 * Password max 72: BCrypt only uses the first 72 bytes of a password.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
        String password
) {
}
