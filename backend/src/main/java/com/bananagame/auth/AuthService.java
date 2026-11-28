/*
 * Banana Game – AuthService.java
 * SERVICE: the rules for creating accounts and checking passwords (VIRTUAL IDENTITY).
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bananagame.common.ApiException;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;

@Service
public class AuthService {

    private final UserRepository users;
    private final BCryptPasswordEncoder passwordEncoder;

    // A hash of a random word. When the username doesn't exist we still check the password
    // against this, so a login takes the same time either way. Otherwise an attacker could
    // measure the time and find out which usernames exist.
    private final String dummyHash;

    public AuthService(UserRepository users, BCryptPasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional
    public User register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (users.existsByUsernameIgnoreCase(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "That username is already taken.");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }

        // BCrypt: salted and slow. The real password is never stored.
        String hash = passwordEncoder.encode(request.password());
        return users.save(new User(username, email, hash));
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
