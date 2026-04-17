package com.mytree.qr.entity;

/**
 * QR Record status
 * 
 * ACTIVE - QR code is valid and can be used for planting
 * INACTIVE - QR code has been disabled
 * EXPIRED - QR code has passed its validity period
 */
public enum QrRecordStatus {
    ACTIVE,
    INACTIVE,
    EXPIRED
}
