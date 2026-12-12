CREATE DATABASE IF NOT EXISTS skillgauge;
USE skillgauge;

-- One row per account. Passwords are stored only as BCrypt hashes.
CREATE TABLE IF NOT EXISTS users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role          VARCHAR(10)  NOT NULL,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

-- One row per resume analysis. The skill lists are stored as newline-separated text.
CREATE TABLE IF NOT EXISTS analyses (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id         BIGINT      NOT NULL,
  job_description TEXT        NOT NULL,
  readiness_score INT         NOT NULL,
  matched_skills  TEXT        NOT NULL,
  missing_skills  TEXT        NOT NULL,
  skills_to_learn TEXT        NOT NULL,
  recommendations TEXT        NOT NULL,
  created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  -- Deleting a user also deletes their analyses.
  CONSTRAINT fk_analyses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  -- Speeds up "show me my analyses".
  INDEX idx_analyses_user (user_id)
);
