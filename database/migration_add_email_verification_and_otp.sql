-- ============================================================
-- Migration: Add Email Verification, Password Reset Tokens & OTP Challenges
-- Target Database: campus_grievance_db (MySQL 8.0+)
-- Description: Non-destructive migration to support secure email OTP
--              verification and password reset without breaking existing users.
-- ============================================================

USE campus_grievance_db;

-- ------------------------------------------------------------
-- 1. Add email_verified column to users table
-- ------------------------------------------------------------
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'users' 
  AND COLUMN_NAME = 'email_verified';

SET @stmt = IF(@col_exists = 0, 
  'ALTER TABLE users ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE', 
  'SELECT "Column email_verified already exists"');
PREPARE add_col FROM @stmt;
EXECUTE add_col;
DEALLOCATE PREPARE add_col;

-- ------------------------------------------------------------
-- 2. Safely migrate existing users to email_verified = TRUE
--    Ensures existing active accounts retain immediate access.
-- ------------------------------------------------------------
UPDATE users SET email_verified = TRUE WHERE email_verified IS NULL OR email_verified = FALSE;

-- ------------------------------------------------------------
-- 3. Add password_changed_at column for server-side JWT invalidation
-- ------------------------------------------------------------
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'users' 
  AND COLUMN_NAME = 'password_changed_at';

SET @stmt = IF(@col_exists = 0, 
  'ALTER TABLE users ADD COLUMN password_changed_at DATETIME DEFAULT NULL', 
  'SELECT "Column password_changed_at already exists"');
PREPARE add_col FROM @stmt;
EXECUTE add_col;
DEALLOCATE PREPARE add_col;

-- ------------------------------------------------------------
-- 4. Add index on email_verified if it does not already exist
-- ------------------------------------------------------------
SET @idx_exists = 0;
SELECT COUNT(*) INTO @idx_exists 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'users' 
  AND INDEX_NAME = 'idx_users_email_verified';

SET @stmt = IF(@idx_exists = 0, 
  'ALTER TABLE users ADD INDEX idx_users_email_verified (email_verified)', 
  'SELECT "Index idx_users_email_verified already exists"');
PREPARE add_idx FROM @stmt;
EXECUTE add_idx;
DEALLOCATE PREPARE add_idx;

-- ------------------------------------------------------------
-- 5. Table: otp_challenges
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS otp_challenges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    otp_verifier VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    resend_available_at DATETIME NOT NULL,
    attempt_count INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 5,
    consumed BOOLEAN NOT NULL DEFAULT FALSE,
    ip_address VARCHAR(50) DEFAULT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_challenges_email_purpose (email, purpose),
    INDEX idx_otp_challenges_consumed (consumed),
    INDEX idx_otp_challenges_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 6. Table: password_reset_tokens
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at DATETIME NOT NULL,
    consumed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_reset_tokens_hash (token_hash),
    INDEX idx_reset_tokens_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
