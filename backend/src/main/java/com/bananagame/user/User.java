/*
 * Banana Game – User.java
 * ENTITY: one row in the "users" table. JPA/Hibernate turns this class into the table
 * and each User object into a row, so we don't have to write SQL for simple things.
 *
 * VIRTUAL IDENTITY: we store passwordHash (BCrypt), never the real password.
 * googleId is for "Sign in with Google" (players from Google have no password).
 * role decides what the player may do (USER or ADMIN).
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.user;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL AUTO_INCREMENT
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String username;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", length = 100) // empty for Google players
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider", nullable = false, length = 10)
    private AuthProvider authProvider = AuthProvider.LOCAL;

    @Column(name = "google_id", unique = true, length = 255)
    private String googleId;

    // The default makes existing rows USER when the column is added to an old database
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10,
            columnDefinition = "varchar(10) not null default 'USER'")
    private UserRole role = UserRole.USER;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    // JPA needs an empty constructor
    protected User() {
    }

    // Normal sign-up with email code and password
    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Sign-up through Google (no password)
    public static User forGoogle(String username, String email, String googleId) {
        User user = new User(username, email, null);
        user.authProvider = AuthProvider.GOOGLE;
        user.googleId = googleId;
        return user;
    }

    // An existing account that signs in with Google for the first time
    public void linkGoogle(String googleId) {
        this.googleId = googleId;
    }

    // Used only by the admin setup (a test, or a manual step). Not reachable from the website.
    public void makeAdmin() {
        this.role = UserRole.ADMIN;
    }

    // Admin page: promote or demote a player
    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public AuthProvider getAuthProvider() { return authProvider; }
    public String getGoogleId() { return googleId; }
    public UserRole getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }
}
