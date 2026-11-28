/*
 * Banana Game – UserRepository.java
 * REPOSITORY: reads and writes the "users" table.
 * Spring writes the SQL for us from the method names, e.g.
 * findByUsernameIgnoreCase → SELECT * FROM users WHERE LOWER(username) = LOWER(?)
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
}
