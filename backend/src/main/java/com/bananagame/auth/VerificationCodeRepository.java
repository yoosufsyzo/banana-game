package com.bananagame.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {

    Optional<VerificationCode> findByEmail(String email);

    void deleteByEmail(String email);
}
