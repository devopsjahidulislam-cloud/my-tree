-- ============================================
-- V3: Fix users role column - change from enum to VARCHAR
-- MyTree Backend - Milestone 2
-- ============================================

-- Change role column from user_role enum to VARCHAR for Hibernate compatibility
ALTER TABLE users 
    ALTER COLUMN role TYPE VARCHAR(20) USING role::text;

-- Set default value
ALTER TABLE users 
    ALTER COLUMN role SET DEFAULT 'PUBLIC';

-- Add constraint for valid role values
ALTER TABLE users
    ADD CONSTRAINT chk_users_role 
    CHECK (role IN ('ADMIN', 'VENDOR', 'FIELD_WORKER', 'PUBLIC'));
