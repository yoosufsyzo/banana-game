/*
 * Banana Game – PasswordConfig.java
 * VIRTUAL IDENTITY: creates the BCrypt password hasher used for every account.
 *
 * Why BCrypt and not SHA-256?
 *  - BCrypt adds a random "salt" to every password, so two players with the same
 *    password get different hashes.
 *  - BCrypt is deliberately SLOW. Strength 12 means 2^12 rounds (about 0.2 s per hash).
 *    That's fine for one login, but makes guessing millions of passwords very slow.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
