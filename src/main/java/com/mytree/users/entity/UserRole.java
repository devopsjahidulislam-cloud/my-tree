package com.mytree.users.entity;

/**
 * User roles for Role-Based Access Control (RBAC)
 * 
 * ADMIN - Full system access, can manage users, review verifications
 * VENDOR - Can create QR codes, upload reference photos
 * FIELD_WORKER - Can submit plantings, scan QR codes
 * PUBLIC - Can view verified trees, basic access
 */
public enum UserRole {
    ADMIN,
    VENDOR,
    FIELD_WORKER,
    PUBLIC
}
