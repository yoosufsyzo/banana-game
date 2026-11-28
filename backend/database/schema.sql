-- Banana Game – database design (MySQL 8)
-- CIS046-3 Software for Enterprise
-- Written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
--
-- You don't need to run this: the backend creates these tables automatically
-- (spring.jpa.hibernate.ddl-auto=update). It's here to document the design,
-- and so the tables can be created by hand if needed.

CREATE DATABASE IF NOT EXISTS banana_game;
USE banana_game;

-- One row per player
CREATE TABLE IF NOT EXISTS users (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    username       VARCHAR(20)  NOT NULL,
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(100) NULL,          -- BCrypt hash; empty for Google players
    auth_provider  VARCHAR(10)  NOT NULL,      -- LOCAL or GOOGLE
    google_id      VARCHAR(255) NULL,
    created_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email),
    UNIQUE KEY uk_users_google_id (google_id)
);

-- One row per finished game
CREATE TABLE IF NOT EXISTS scores (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,           -- who played (links to users.id)
    difficulty  VARCHAR(10) NOT NULL,           -- EASY, MEDIUM or HARD
    score       INT         NOT NULL,
    correct     INT         NOT NULL,
    played_at   DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_scores_difficulty_score (difficulty, score),
    CONSTRAINT fk_scores_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Example: the leaderboard query (top 10 Medium scores)
-- SELECT u.username, s.score, s.correct, s.played_at
-- FROM scores s JOIN users u ON u.id = s.user_id
-- WHERE s.difficulty = 'MEDIUM'
-- ORDER BY s.score DESC, s.played_at ASC
-- LIMIT 10;
