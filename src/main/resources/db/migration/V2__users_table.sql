-- ============================================
-- V2: Users Table
-- MyTree Backend - Milestone 2
-- ============================================

-- User roles enum (if not exists from V1)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role') THEN
        CREATE TYPE user_role AS ENUM ('ADMIN', 'VENDOR', 'FIELD_WORKER', 'PUBLIC');
    END IF;
END$$;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Firebase Authentication
    firebase_uid VARCHAR(128) UNIQUE NOT NULL,
    
    -- Profile Information
    name VARCHAR(255),
    phone_e164 VARCHAR(20),  -- E.164 format: +8801712345678
    email VARCHAR(255),
    avatar_url VARCHAR(512),
    
    -- Role-Based Access Control
    role user_role NOT NULL DEFAULT 'PUBLIC',
    
    -- Status
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Audit Fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for common queries
CREATE INDEX IF NOT EXISTS idx_users_firebase_uid ON users(firebase_uid);
CREATE INDEX IF NOT EXISTS idx_users_phone_e164 ON users(phone_e164);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);

-- Updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to users table
DROP TRIGGER IF EXISTS update_users_updated_at ON users;
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Comments for documentation
COMMENT ON TABLE users IS 'MyTree user accounts linked to Firebase Auth';
COMMENT ON COLUMN users.firebase_uid IS 'Unique identifier from Firebase Authentication';
COMMENT ON COLUMN users.phone_e164 IS 'Phone number in E.164 format (e.g., +8801712345678)';
COMMENT ON COLUMN users.role IS 'User role for RBAC: ADMIN, VENDOR, FIELD_WORKER, PUBLIC';
