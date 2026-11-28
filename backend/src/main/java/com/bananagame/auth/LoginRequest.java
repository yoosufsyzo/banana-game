/*
 * Banana Game – LoginRequest.java
 * The JSON the browser sends to log in: { username, password }.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Please enter your username and password.") String username,
        @NotBlank(message = "Please enter your username and password.") String password
) {
}
