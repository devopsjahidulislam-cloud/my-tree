-- PostgreSQL initialization script
-- This runs automatically when the container first starts

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enable PostGIS extension (for future geo queries)
-- CREATE EXTENSION IF NOT EXISTS postgis;

-- Log successful initialization
DO $$
BEGIN
    RAISE NOTICE 'MyTree database initialized successfully!';
END $$;
