package com.bananagame.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Step 1 of sign-up: "please email me a code"
public record SendCodeRequest(
        @NotBlank(message = "Please enter your email.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 255, message = "Email is too long.")
        String email
) {
}
