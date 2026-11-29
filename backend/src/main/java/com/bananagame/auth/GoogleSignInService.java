/*
 * Banana Game – GoogleSignInService.java
 * "Sign in with Google". The browser gets an ID token from Google. THIS code checks the
 * token really came from Google and is for our app (the Client ID). Only then do we let
 * the player in. We never trust the browser's word about who it is.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bananagame.common.ApiException;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

@Service
public class GoogleSignInService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final GoogleIdTokenVerifier verifier;
    private final UserRepository users;

    public GoogleSignInService(@Value("${app.google.client-id}") String clientId, UserRepository users) {
        // The verifier only accepts tokens whose "audience" is OUR Client ID
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(List.of(clientId))
                .build();
        this.users = users;
    }

    @Transactional
    public User signIn(String credential) {
        Payload payload = verifyWithGoogle(credential);

        if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Your Google email is not verified.");
        }

        String googleId = payload.getSubject(); // Google's permanent ID for this person
        String email = payload.getEmail().toLowerCase(Locale.ROOT);

        // 1. Already signed up with Google before?
        var byGoogleId = users.findByGoogleId(googleId);
        if (byGoogleId.isPresent()) {
            return byGoogleId.get();
        }

        // 2. Already has an account with this email (it was verified by our email code)? Link it.
        var byEmail = users.findByEmailIgnoreCase(email);
        if (byEmail.isPresent()) {
            User existing = byEmail.get();
            existing.linkGoogle(googleId);
            return users.save(existing);
        }

        // 3. New player: create an account with no password
        return users.save(User.forGoogle(uniqueUsername(email), email, googleId));
    }

    private Payload verifyWithGoogle(String credential) {
        try {
            GoogleIdToken token = verifier.verify(credential);
            if (token != null) {
                return token.getPayload();
            }
        } catch (GeneralSecurityException | IOException | IllegalArgumentException e) {
            // fall through to the same message below
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Google sign-in failed. Please try again.");
    }

    // Make a username from the email, e.g. "jane.doe@gmail.com" → "jane_doe".
    // If it is taken, add 4 random digits.
    private String uniqueUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).replaceAll("[^A-Za-z0-9_]", "_");
        if (base.length() > 14) {
            base = base.substring(0, 14);
        }
        if (base.length() < 3) {
            base = "player";
        }
        String candidate = base;
        while (users.existsByUsernameIgnoreCase(candidate)) {
            candidate = base + "_" + (1000 + RANDOM.nextInt(9000));
        }
        return candidate;
    }
}
