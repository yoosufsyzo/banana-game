/*
 * Banana Game – AuthController.java
 * CONTROLLER: the web addresses for accounts. It receives the request, asks the services
 * to do the work, and sends back JSON. These match what the frontend's backend.js calls.
 *
 *   POST /api/auth/send-code  step 1 of sign-up: email me a 6-digit code
 *   POST /api/auth/register   step 2 of sign-up: check the code and create the account (no login)
 *   POST /api/auth/login      log in
 *   POST /api/auth/google     log in with a Google account
 *   POST /api/auth/logout     log out
 *   GET  /api/auth/me         who is logged in? (401 if nobody)
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bananagame.user.User;
import com.bananagame.user.UserResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final GoogleSignInService googleSignInService;
    private final SessionService sessionService;

    public AuthController(AuthService authService, GoogleSignInService googleSignInService,
                          SessionService sessionService) {
        this.authService = authService;
        this.googleSignInService = googleSignInService;
        this.sessionService = sessionService;
    }

    @PostMapping("/send-code")
    public Map<String, String> sendCode(@Valid @RequestBody SendCodeRequest body) {
        authService.sendRegistrationCode(body.email());
        return Map.of("message", "We sent a 6-digit code to your email.");
    }

    // Registering does NOT log the player in. They go to the login page afterwards.
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest body) {
        User user = authService.register(body);
        return UserResponse.from(user);
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        User user = authService.login(body.username(), body.password());
        sessionService.start(request, user);
        return UserResponse.from(user);
    }

    @PostMapping("/google")
    public UserResponse google(@Valid @RequestBody GoogleLoginRequest body, HttpServletRequest request) {
        User user = googleSignInService.signIn(body.credential());
        sessionService.start(request, user);
        return UserResponse.from(user);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        sessionService.end(request);
    }

    @GetMapping("/me")
    public UserResponse me(HttpServletRequest request) {
        return UserResponse.from(sessionService.requireUser(request));
    }
}
