/**
 * QR Code generation module for MyTree Backend
 * 
 * Handles single and batch QR code generation for plants.
 * 
 * Endpoints:
 * - POST /api/vendor/qr/single: Create single QR
 * - POST /api/vendor/qr/batch: Create batch QR
 * - GET /api/qr/{recordId}: Get QR info (public scan)
 */
package com.mytree.qr;
