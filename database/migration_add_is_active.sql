-- ============================================================
-- Migration: Add is_active column to users table
-- Target Database: campus_grievance_db (MySQL 8.0+)
-- Description: Non-destructive migration to add is_active column
--              with default TRUE and ensure all existing users remain ACTIVE.
-- ============================================================

USE campus_grievance_db;

-- 1. Add is_active column if it does not already exist
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'users' 
  AND COLUMN_NAME = 'is_active';

SET @stmt = IF(@col_exists = 0, 
  'ALTER TABLE users ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE', 
  'SELECT "Column is_active already exists"');
PREPARE add_col FROM @stmt;
EXECUTE add_col;
DEALLOCATE PREPARE add_col;

-- 2. Ensure all existing users are active (default: TRUE)
UPDATE users SET is_active = TRUE WHERE is_active IS NULL OR is_active = FALSE;

-- 3. Add index on is_active if it does not already exist
SET @idx_exists = 0;
SELECT COUNT(*) INTO @idx_exists 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'users' 
  AND INDEX_NAME = 'idx_users_is_active';

SET @stmt = IF(@idx_exists = 0, 
  'ALTER TABLE users ADD INDEX idx_users_is_active (is_active)', 
  'SELECT "Index idx_users_is_active already exists"');
PREPARE add_idx FROM @stmt;
EXECUTE add_idx;
DEALLOCATE PREPARE add_idx;
