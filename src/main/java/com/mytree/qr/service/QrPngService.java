package com.mytree.qr.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for generating QR code images
 * 
 * Uses ZXing library for QR code generation.
 */
@Slf4j
@Service
public class QrPngService {

    @Value("${app.base-url:https://mytree.space}")
    private String baseUrl;

    @Value("${app.qr.size:300}")
    private int qrSize;

    @Value("${app.qr.margin:1}")
    private int qrMargin;

    /**
     * Generate QR code URL for a record
     * 
     * @param recordId QR record UUID
     * @return Full URL that the QR code points to
     */
    public String generateQrUrl(UUID recordId) {
        return String.format("%s/scan?recordId=%s", baseUrl, recordId);
    }

    /**
     * Generate QR code PNG as byte array
     * 
     * @param content Content to encode in QR code
     * @return PNG image as byte array
     * @throws IOException if image generation fails
     */
    public byte[] generateQrPng(String content) throws IOException {
        return generateQrPng(content, qrSize, qrSize);
    }

    /**
     * Generate QR code PNG as byte array with custom size
     * 
     * @param content Content to encode in QR code
     * @param width Image width in pixels
     * @param height Image height in pixels
     * @return PNG image as byte array
     * @throws IOException if image generation fails
     */
    public byte[] generateQrPng(String content, int width, int height) throws IOException {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            
            // QR code hints for better quality
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, qrMargin);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            log.debug("Generated QR code PNG for content: {} ({}x{})", 
                    content.substring(0, Math.min(50, content.length())), width, height);
            
            return outputStream.toByteArray();
        } catch (WriterException e) {
            log.error("Failed to generate QR code for content: {}", content, e);
            throw new IOException("Failed to generate QR code", e);
        }
    }

    /**
     * Generate QR code PNG for a record ID
     * 
     * @param recordId QR record UUID
     * @return PNG image as byte array
     * @throws IOException if image generation fails
     */
    public byte[] generateQrPngForRecord(UUID recordId) throws IOException {
        String qrUrl = generateQrUrl(recordId);
        return generateQrPng(qrUrl);
    }
}
