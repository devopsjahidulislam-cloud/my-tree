-- Seed admin user for development/testing
-- This user can be used with token: mock-token-admin

INSERT INTO users (id, firebase_uid, name, phone_e164, email, role, is_active, created_at, updated_at)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'mock-admin',
    'System Admin',
    '+8801700000001',
    'admin@mytree.space',
    'ADMIN',
    true,
    NOW(),
    NOW()
)
ON CONFLICT (firebase_uid) DO UPDATE SET
    role = 'ADMIN',
    updated_at = NOW();

-- Seed vendor user for testing QR endpoints
-- This user can be used with token: mock-token-vendor

INSERT INTO users (id, firebase_uid, name, phone_e164, email, role, is_active, created_at, updated_at)
VALUES (
    'a0000000-0000-0000-0000-000000000002',
    'mock-vendor',
    'Test Vendor',
    '+8801700000002',
    'vendor@mytree.space',
    'VENDOR',
    true,
    NOW(),
    NOW()
)
ON CONFLICT (firebase_uid) DO UPDATE SET
    role = 'VENDOR',
    updated_at = NOW();

-- Seed a vendor entity for the vendor user
INSERT INTO vendors (id, user_id, name, contact_phone, created_at, updated_at)
VALUES (
    'b0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000002',
    'Test Nursery',
    '+8801700000002',
    NOW(),
    NOW()
)
ON CONFLICT (id) DO NOTHING;
