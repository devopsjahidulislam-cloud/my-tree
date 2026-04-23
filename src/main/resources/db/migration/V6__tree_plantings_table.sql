-- ============================================
-- M4: Tree Plantings Table
-- ============================================
-- This migration creates the tree_plantings table for recording planted trees.
-- 
-- Features:
-- - GPS coordinates with Bangladesh bounds check
-- - Link to QR records and specific plants
-- - AI verification status tracking
-- - Idempotency via request_id
-- - Photo URLs stored as JSON array
-- ============================================

-- Tree Plantings Table
CREATE TABLE tree_plantings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Link to QR record (which QR was scanned)
    qr_record_id UUID NOT NULL REFERENCES qr_records(id) ON DELETE RESTRICT,
    
    -- Link to specific plant in the QR (for BATCH type QRs)
    qr_record_plant_id UUID REFERENCES qr_record_plants(id) ON DELETE SET NULL,
    
    -- Who planted this tree
    planted_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    
    -- GPS Coordinates (Bangladesh bounds: 20.5-26.6 lat, 88.0-92.7 lng)
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    
    -- When was it planted
    planted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    
    -- Photo URLs (stored as JSON array for simplicity)
    photo_urls JSONB NOT NULL DEFAULT '[]'::jsonb,
    
    -- AI Verification status
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- PENDING: Waiting for AI verification
    -- VERIFIED: AI confirmed photos match
    -- FLAGGED: Needs manual review
    -- REJECTED: Photos don't match
    
    -- AI verification details
    ai_similarity_score DECIMAL(5, 2),
    ai_justification TEXT,
    ai_model VARCHAR(50),
    ai_verified_at TIMESTAMP WITH TIME ZONE,
    
    -- Admin review fields
    reviewed_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    reviewed_at TIMESTAMP WITH TIME ZONE,
    review_notes TEXT,
    
    -- Optional notes from planter
    notes TEXT,
    
    -- Idempotency key (prevents duplicate submissions)
    request_id VARCHAR(255) NOT NULL UNIQUE,
    
    -- Audit fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes for performance
CREATE INDEX idx_plantings_qr_record_id ON tree_plantings(qr_record_id);
CREATE INDEX idx_plantings_planted_by_user_id ON tree_plantings(planted_by_user_id);
CREATE INDEX idx_plantings_verification_status ON tree_plantings(verification_status);
CREATE INDEX idx_plantings_planted_at ON tree_plantings(planted_at);
CREATE INDEX idx_plantings_request_id ON tree_plantings(request_id);
CREATE INDEX idx_plantings_created_at ON tree_plantings(created_at);

-- Spatial index for map queries (using btree on lat/lng for now)
-- For production with heavy map usage, consider PostGIS
CREATE INDEX idx_plantings_latitude ON tree_plantings(latitude);
CREATE INDEX idx_plantings_longitude ON tree_plantings(longitude);

-- Composite index for map bounding box queries
CREATE INDEX idx_plantings_location ON tree_plantings(latitude, longitude);

-- Comment on table
COMMENT ON TABLE tree_plantings IS 'Records of tree plantings with GPS coordinates and verification status';