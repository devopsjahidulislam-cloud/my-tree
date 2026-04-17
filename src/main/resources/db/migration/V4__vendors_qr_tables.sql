-- ============================================
-- V4: Vendors and QR Records Tables
-- MyTree Backend - Milestone 3
-- ============================================

-- ===========================================
-- ENUM TYPES
-- ===========================================

-- Plant categories
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'plant_category') THEN
        CREATE TYPE plant_category AS ENUM (
            'FRUIT',
            'TIMBER',
            'MEDICINAL',
            'ORNAMENTAL',
            'SHADE',
            'OTHER'
        );
    END IF;
END$$;

-- Plant sizes
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'plant_size') THEN
        CREATE TYPE plant_size AS ENUM (
            'SMALL',
            'MEDIUM',
            'LARGE'
        );
    END IF;
END$$;

-- QR record types
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'qr_record_type') THEN
        CREATE TYPE qr_record_type AS ENUM (
            'SINGLE',
            'BATCH'
        );
    END IF;
END$$;

-- QR record status
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'qr_record_status') THEN
        CREATE TYPE qr_record_status AS ENUM (
            'ACTIVE',
            'INACTIVE',
            'EXPIRED'
        );
    END IF;
END$$;

-- ===========================================
-- VENDORS TABLE
-- ===========================================

CREATE TABLE IF NOT EXISTS vendors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Vendor Information
    name VARCHAR(255) NOT NULL,
    contact_name VARCHAR(255),
    contact_phone VARCHAR(20),
    contact_email VARCHAR(255),
    address TEXT,
    
    -- Link to user account (optional)
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    
    -- Status
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Audit Fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(128),
    updated_by VARCHAR(128)
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_vendors_user_id ON vendors(user_id);
CREATE INDEX IF NOT EXISTS idx_vendors_name ON vendors(name);
CREATE INDEX IF NOT EXISTS idx_vendors_is_active ON vendors(is_active);

-- ===========================================
-- QR RECORDS TABLE (Header)
-- ===========================================

CREATE TABLE IF NOT EXISTS qr_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- QR Type (SINGLE or BATCH)
    type VARCHAR(10) NOT NULL,
    
    -- Vendor who created this QR
    vendor_id UUID REFERENCES vendors(id) ON DELETE SET NULL,
    
    -- User who created this QR (for non-vendor users)
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    
    -- Batch info (only for BATCH type)
    batch_name VARCHAR(255),
    
    -- Status
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    
    -- QR URL (mytree.space/scan?recordId=uuid)
    qr_url VARCHAR(512),
    qr_png_url VARCHAR(512),
    
    -- Audit Fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_qr_records_vendor_id ON qr_records(vendor_id);
CREATE INDEX IF NOT EXISTS idx_qr_records_created_by_user_id ON qr_records(created_by_user_id);
CREATE INDEX IF NOT EXISTS idx_qr_records_type ON qr_records(type);
CREATE INDEX IF NOT EXISTS idx_qr_records_status ON qr_records(status);
CREATE INDEX IF NOT EXISTS idx_qr_records_created_at ON qr_records(created_at);

-- ===========================================
-- QR RECORD PLANTS TABLE (Items)
-- ===========================================

CREATE TABLE IF NOT EXISTS qr_record_plants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Parent QR Record
    qr_record_id UUID NOT NULL REFERENCES qr_records(id) ON DELETE CASCADE,
    
    -- Plant Information
    plant_name VARCHAR(255) NOT NULL,
    category VARCHAR(20), -- FRUIT, TIMBER, MEDICINAL, ORNAMENTAL, SHADE, OTHER
    size VARCHAR(10),     -- SMALL, MEDIUM, LARGE
    description TEXT,
    
    -- Planting status
    is_planted BOOLEAN NOT NULL DEFAULT FALSE,
    planted_at TIMESTAMP WITH TIME ZONE,
    
    -- Audit Fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_qr_record_plants_qr_record_id ON qr_record_plants(qr_record_id);
CREATE INDEX IF NOT EXISTS idx_qr_record_plants_category ON qr_record_plants(category);
CREATE INDEX IF NOT EXISTS idx_qr_record_plants_is_planted ON qr_record_plants(is_planted);

-- ===========================================
-- VENDOR PHOTOS TABLE (Reference Photos)
-- ===========================================

CREATE TABLE IF NOT EXISTS vendor_photos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Link to QR Record Plant
    qr_record_plant_id UUID NOT NULL REFERENCES qr_record_plants(id) ON DELETE CASCADE,
    
    -- Photo URLs
    url VARCHAR(512) NOT NULL,
    thumbnail_url VARCHAR(512),
    
    -- File metadata
    file_name VARCHAR(255),
    file_size BIGINT,
    content_type VARCHAR(100),
    
    -- Order (for displaying multiple photos)
    display_order INT NOT NULL DEFAULT 0,
    
    -- Audit Fields
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_vendor_photos_qr_record_plant_id ON vendor_photos(qr_record_plant_id);
CREATE INDEX IF NOT EXISTS idx_vendor_photos_display_order ON vendor_photos(display_order);

-- ===========================================
-- UPDATED_AT TRIGGERS
-- ===========================================

-- Vendors updated_at trigger
DROP TRIGGER IF EXISTS update_vendors_updated_at ON vendors;
CREATE TRIGGER update_vendors_updated_at
    BEFORE UPDATE ON vendors
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- QR Records updated_at trigger
DROP TRIGGER IF EXISTS update_qr_records_updated_at ON qr_records;
CREATE TRIGGER update_qr_records_updated_at
    BEFORE UPDATE ON qr_records
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- QR Record Plants updated_at trigger
DROP TRIGGER IF EXISTS update_qr_record_plants_updated_at ON qr_record_plants;
CREATE TRIGGER update_qr_record_plants_updated_at
    BEFORE UPDATE ON qr_record_plants
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ===========================================
-- COMMENTS
-- ===========================================

COMMENT ON TABLE vendors IS 'Plant vendors/nurseries that provide plants and create QR codes';
COMMENT ON TABLE qr_records IS 'QR code records - can be SINGLE (one plant) or BATCH (multiple plants)';
COMMENT ON TABLE qr_record_plants IS 'Individual plants within a QR record';
COMMENT ON TABLE vendor_photos IS 'Reference photos uploaded by vendors for verification';

COMMENT ON COLUMN qr_records.type IS 'SINGLE = one plant per QR, BATCH = multiple plants per QR';
COMMENT ON COLUMN qr_records.status IS 'ACTIVE = can be used, INACTIVE = disabled, EXPIRED = past validity';
COMMENT ON COLUMN qr_record_plants.is_planted IS 'TRUE when this plant has been submitted in a planting record';
