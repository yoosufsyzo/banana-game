/*
 * Banana Game – VerificationCode.java
 * ENTITY: the 6-digit sign-up code sent to a player's email.
 * We store only a BCrypt HASH of the code (like a password), never the code itself.
 * The code expires after 5 minutes and allows 3 wrong tries.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "verification_codes")
public class VerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "code_hash", nullable = false, length = 100)
    private String codeHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "attempts_left", nullable = false)
    private int attemptsLeft;

    protected VerificationCode() {
    }

    public VerificationCode(String email, String codeHash, Instant expiresAt, int attemptsLeft) {
        this.email = email;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.attemptsLeft = attemptsLeft;
    }

    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }

    public void useAttempt() {
        attemptsLeft--;
    }

    public String getCodeHash() { return codeHash; }
    public int getAttemptsLeft() { return attemptsLeft; }
}
