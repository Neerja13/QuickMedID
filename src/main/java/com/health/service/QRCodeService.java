package com.health.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.health.entity.QRInfo;
import com.health.entity.User;
import com.health.repository.QRInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class QRCodeService {

    @Autowired
    private QRInfoRepository qrInfoRepository;

    @Value("${app.qr.storage.path:qr-codes}")
    private String qrStoragePath;

    @Value("${app.base.url:http://localhost:8080}")
    private String baseUrl;

    /**
     * Generate QR code for a user
     * @param user the user for whom to generate QR code
     * @return QRInfo object containing the generated QR code information
     */
    public QRInfo generateQRCode(User user) {
        try {
            // Create QR storage directory if it doesn't exist
            createQRStorageDirectory();

            // Generate unique URL for the user
            String qrUrl = baseUrl + "/user/health/" + user.getId();
            
            // Generate QR code image
            String qrFileName = "qr_" + user.getId() + "_" + System.currentTimeMillis() + ".png";
            String qrFilePath = qrStoragePath + File.separator + qrFileName;
            
            // Create QR code image
            BufferedImage qrImage = generateQRCodeImage(qrUrl, 300, 300);
            
            // Save QR code image to file
            File qrFile = new File(qrFilePath);
            ImageIO.write(qrImage, "PNG", qrFile);

            // Check if QR info already exists for this user
            Optional<QRInfo> existingQRInfo = qrInfoRepository.findByUser(user);
            
            QRInfo qrInfo;
            if (existingQRInfo.isPresent()) {
                // Update existing QR info
                qrInfo = existingQRInfo.get();
                
                // Delete old QR file if it exists
                File oldQrFile = new File(qrInfo.getQrPath());
                if (oldQrFile.exists()) {
                    oldQrFile.delete();
                }
            } else {
                // Create new QR info
                qrInfo = new QRInfo();
                qrInfo.setUser(user);
            }

            // Update QR info
            qrInfo.setQrPath(qrFilePath);
            qrInfo.setQrUrl(qrUrl);

            return qrInfoRepository.save(qrInfo);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code for user: " + user.getId(), e);
        }
    }

    /**
     * Generate QR code image
     * @param content the content to encode in the QR code
     * @param width the width of the QR code image
     * @param height the height of the QR code image
     * @return BufferedImage containing the QR code
     */
    private BufferedImage generateQRCodeImage(String content, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2);

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

        BufferedImage qrImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = qrImage.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(Color.BLACK);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (bitMatrix.get(x, y)) {
                    graphics.fillRect(x, y, 1, 1);
                }
            }
        }

        graphics.dispose();
        return qrImage;
    }

    /**
     * Get QR info for a user
     * @param userId the user ID
     * @return Optional containing the QR info if found
     */
    public Optional<QRInfo> getQRInfoByUserId(Long userId) {
        return qrInfoRepository.findByUserId(userId);
    }

    /**
     * Check if QR info exists for a user
     * @param userId the user ID
     * @return true if QR info exists, false otherwise
     */
    public boolean hasQRInfo(Long userId) {
        return qrInfoRepository.existsByUserId(userId);
    }

    /**
     * Delete QR info for a user
     * @param userId the user ID
     */
    public void deleteQRInfo(Long userId) {
        Optional<QRInfo> qrInfo = qrInfoRepository.findByUserId(userId);
        if (qrInfo.isPresent()) {
            // Delete QR file
            File qrFile = new File(qrInfo.get().getQrPath());
            if (qrFile.exists()) {
                qrFile.delete();
            }
            
            // Delete from database
            qrInfoRepository.deleteByUserId(userId);
        }
    }

    /**
     * Create QR storage directory if it doesn't exist
     */
    private void createQRStorageDirectory() throws IOException {
        Path qrPath = Paths.get(qrStoragePath);
        if (!Files.exists(qrPath)) {
            Files.createDirectories(qrPath);
        }
    }

    /**
     * Get QR code file as byte array
     * @param qrPath the path to the QR code file
     * @return byte array containing the QR code image
     */
    public byte[] getQRCodeAsBytes(String qrPath) {
        try {
            Path path = Paths.get(qrPath);
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read QR code file: " + qrPath, e);
        }
    }
} 