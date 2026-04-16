-- ============================================
-- V1__init.sql
-- MyTree Backend - Initial Database Setup
-- ============================================

-- Enable UUID extension (if not already enabled by Docker init)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create enum types for later use
-- (We'll create tables in subsequent migrations)

-- Verification Status Enum
DO $$ BEGIN
    CREATE TYPE verification_status AS ENUM ('PENDING', 'VERIFIED', 'FLAGGED', 'REJECTED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- User Role Enum
DO $$ BEGIN
    CREATE TYPE user_role AS ENUM ('ADMIN', 'VENDOR', 'FIELD_WORKER', 'PUBLIC');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- QR Record Type Enum
DO $$ BEGIN
    CREATE TYPE qr_type AS ENUM ('SINGLE', 'BATCH');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Plant Category Enum
DO $$ BEGIN
    CREATE TYPE plant_category AS ENUM ('FRUIT', 'TIMBER', 'MEDICINAL', 'ORNAMENTAL', 'SHADE', 'OTHER');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Plant Size Enum
DO $$ BEGIN
    CREATE TYPE plant_size AS ENUM ('SMALL', 'MEDIUM', 'LARGE');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Job Status Enum
DO $$ BEGIN
    CREATE TYPE job_status AS ENUM ('QUEUED', 'RUNNING', 'SUCCESS', 'FAILED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Admin Review Decision Enum
DO $$ BEGIN
    CREATE TYPE review_decision AS ENUM ('APPROVE', 'REJECT');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Log successful migration
DO $$
BEGIN
    RAISE NOTICE 'V1__init.sql migration completed successfully!';
END $$;
