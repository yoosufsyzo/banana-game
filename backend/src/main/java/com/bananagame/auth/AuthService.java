/*
 * Banana Game – AuthService.java
 * SERVICE: the rules for creating accounts and checking passwords (VIRTUAL IDENTITY).
 *
 * Sign-up is 2 steps:
 *   1. sendRegistrationCode: check the email is free, make a 6-digit code, email it.
 *   2. register: check the code, then create the account. Registering does NOT log you in.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bananagame.common.ApiException;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;

@Service
public class AuthService {

    private static final int CODE_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final VerificationCodeRepository codes;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder;

    // A hash of a random word. When the username doesn't exist we still check the password
    // against this, so a login takes the same time either way. Otherwise an attacker could
    // measure the time and find out which usernames exist.
    private final String dummyHash;

    public AuthService(UserRepository users, VerificationCodeRepository codes,
                       EmailService emailService, BCryptPasswordEncoder passwordEncoder) {
        this.users = users;
        this.codes = codes;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    // STEP 1: email a new 6-digit code. Any older code for this email is thrown away.
    // noRollbackFor: if we answer with an error, the code row is still saved as it should be.
    @Transactional(noRollbackFor = ApiException.class)
    public void sendRegistrationCode(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));

        codes.deleteByEmail(email);
        codes.flush(); // delete the old row BEFORE inserting the new one (email is unique)
        // Only the hash is stored. Even the database owner can't read the code.
        codes.save(new VerificationCode(email, passwordEncoder.encode(code),
                Instant.now().plus(CODE_MINUTES, ChronoUnit.MINUTES), MAX_ATTEMPTS));

        emailService.sendVerificationCode(email, code);
    }

    // STEP 2: check the code, then create the account (with role USER).
    @Transactional(noRollbackFor = ApiException.class)
    public User register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (users.existsByUsernameIgnoreCase(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "That username is already taken.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }

        checkVerificationCode(email, request.code());

        // BCrypt: salted and slow. The real password is never stored.
        String hash = passwordEncoder.encode(request.password());
        return users.save(new User(username, email, hash));
    }

    private void checkVerificationCode(String email, String code) {
        VerificationCode row = codes.findByEmail(email).orElseThrow(() ->
                new ApiException(HttpStatus.BAD_REQUEST, "Please ask for a verification code first."));

        if (row.isExpired(Instant.now())) {
            codes.delete(row);
            throw new ApiException(HttpStatus.BAD_REQUEST, "That code has expired. Please ask for a new one.");
        }
        if (row.getAttemptsLeft() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Too many wrong attempts. Please ask for a new code.");
        }
        if (!passwordEncoder.matches(code, row.getCodeHash())) {
            row.useAttempt(); // saved, thanks to noRollbackFor
            throw new ApiException(HttpStatus.BAD_REQUEST, "That code is not correct.");
        }

        codes.delete(row); // a code works only once
    }

    public User login(String username, String password) {
        User user = users.findByUsernameIgnoreCase(username.trim()).orElse(null);
        String hashToCheck = (user != null && user.getPasswordHash() != null)
                ? user.getPasswordHash()
                : dummyHash;

        boolean passwordOk = passwordEncoder.matches(password, hashToCheck);

        // Same message whether the username or the password was wrong,
        // so attackers can't find out which usernames exist.
        if (user == null || user.getPasswordHash() == null || !passwordOk) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password.");
        }
        return user;
    }
}
