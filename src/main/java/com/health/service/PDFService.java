package com.health.service;

import com.health.entity.MedicalInfo;
import com.health.entity.QRInfo;
import com.health.entity.User;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

@Service
public class PDFService {

    @Autowired
    private QRCodeService qrCodeService;

    /**
     * Generate health card PDF for a user
     * @param user the user
     * @param medicalInfo the medical information
     * @return byte array containing the PDF
     */
    public byte[] generateHealthCardPDF(User user, MedicalInfo medicalInfo) {
        try {
            // Get or generate QR code
            Optional<QRInfo> qrInfo = qrCodeService.getQRInfoByUserId(user.getId());
            if (qrInfo.isEmpty()) {
                qrInfo = Optional.of(qrCodeService.generateQRCode(user));
            }

            // Generate QR code image as base64
            byte[] qrImageBytes = qrCodeService.getQRCodeAsBytes(qrInfo.get().getQrPath());
            String qrImageBase64 = Base64.getEncoder().encodeToString(qrImageBytes);

            // Generate HTML content for the health card
            String htmlContent = generateHealthCardHTML(user, medicalInfo, qrImageBase64);

            // Convert HTML to PDF
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            
            // Convert HTML string to InputStream
            ByteArrayInputStream htmlInputStream = new ByteArrayInputStream(htmlContent.getBytes("UTF-8"));
            HtmlConverter.convertToPdf(htmlInputStream, pdf);
            
            byte[] pdfBytes = baos.toByteArray();
            baos.close();
            
            return pdfBytes;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate health card PDF for user: " + user.getId(), e);
        }
    }

    /**
     * Generate health card PNG for a user
     * @param user the user
     * @param medicalInfo the medical information
     * @return byte array containing the PNG
     */
    public byte[] generateHealthCardPNG(User user, MedicalInfo medicalInfo) {
        try {
            // Get or generate QR code
            Optional<QRInfo> qrInfo = qrCodeService.getQRInfoByUserId(user.getId());
            if (qrInfo.isEmpty()) {
                qrInfo = Optional.of(qrCodeService.generateQRCode(user));
            }

            // Generate QR code image
            byte[] qrImageBytes = qrCodeService.getQRCodeAsBytes(qrInfo.get().getQrPath());
            BufferedImage qrImage = ImageIO.read(new ByteArrayInputStream(qrImageBytes));

            // Create health card image
            BufferedImage healthCardImage = createHealthCardImage(user, medicalInfo, qrImage);

            // Convert to PNG bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(healthCardImage, "PNG", baos);
            byte[] pngBytes = baos.toByteArray();
            baos.close();

            return pngBytes;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate health card PNG for user: " + user.getId(), e);
        }
    }

    /**
     * Create health card as BufferedImage
     * @param user the user
     * @param medicalInfo the medical information
     * @param qrImage the QR code image
     * @return BufferedImage containing the health card
     */
    private BufferedImage createHealthCardImage(User user, MedicalInfo medicalInfo, BufferedImage qrImage) {
        int width = 800;
        int height = 500;
        
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // Enable anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Create gradient background
        GradientPaint gradient = new GradientPaint(0, 0, new Color(102, 126, 234), width, height, new Color(118, 75, 162));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);
        
        // Set white color for text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 28));
        
        // Draw title
        String title = "Emergency Health Card";
        FontMetrics titleMetrics = g2d.getFontMetrics();
        int titleX = (width - titleMetrics.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 50);
        
        // Draw subtitle
        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        String subtitle = "Medical Information & Emergency Contact";
        FontMetrics subtitleMetrics = g2d.getFontMetrics();
        int subtitleX = (width - subtitleMetrics.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subtitleX, 80);
        
        // Draw medical information
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        int y = 120;
        int leftMargin = 50;
        
        // Personal Information
        g2d.drawString("FULL NAME: " + medicalInfo.getFullName(), leftMargin, y);
        y += 25;
        g2d.drawString("BLOOD GROUP: " + medicalInfo.getBloodGroup(), leftMargin, y);
        y += 25;
        g2d.drawString("AGE: " + medicalInfo.getAge() + " years", leftMargin, y);
        y += 25;
        g2d.drawString("GENDER: " + medicalInfo.getGender(), leftMargin, y);
        y += 25;
        
        // Allergies (if any)
        if (medicalInfo.getKnownAllergies() != null && !medicalInfo.getKnownAllergies().isEmpty()) {
            g2d.drawString("KNOWN ALLERGIES: " + medicalInfo.getKnownAllergies(), leftMargin, y);
            y += 25;
        }
        
        // Emergency Contact
        y += 20;
        g2d.setColor(new Color(255, 107, 107));
        g2d.drawString("EMERGENCY CONTACT:", leftMargin, y);
        y += 25;
        g2d.setColor(Color.WHITE);
        g2d.drawString("Name: " + medicalInfo.getEmergencyContactName(), leftMargin, y);
        y += 25;
        g2d.drawString("Phone: " + medicalInfo.getEmergencyContactNumber(), leftMargin, y);
        
        // Draw QR code on the right side
        int qrSize = 150;
        int qrX = width - qrSize - 50;
        int qrY = 120;
        
        // White background for QR code
        g2d.setColor(Color.WHITE);
        g2d.fillRect(qrX - 10, qrY - 10, qrSize + 20, qrSize + 40);
        
        // Draw QR code
        g2d.drawImage(qrImage, qrX, qrY, qrSize, qrSize, null);
        
        // QR code text
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        String qrText = "Scan for digital health record";
        FontMetrics qrTextMetrics = g2d.getFontMetrics();
        int qrTextX = qrX + (qrSize - qrTextMetrics.stringWidth(qrText)) / 2;
        g2d.drawString(qrText, qrTextX, qrY + qrSize + 20);
        
        // Footer
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        String footer = "Generated on " + medicalInfo.getUpdatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + " | Health System";
        FontMetrics footerMetrics = g2d.getFontMetrics();
        int footerX = (width - footerMetrics.stringWidth(footer)) / 2;
        g2d.drawString(footer, footerX, height - 30);
        
        g2d.dispose();
        return image;
    }

    /**
     * Generate HTML content for the health card
     * @param user the user
     * @param medicalInfo the medical information
     * @param qrImageBase64 base64 encoded QR code image
     * @return HTML string
     */
    private String generateHealthCardHTML(User user, MedicalInfo medicalInfo, String qrImageBase64) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        margin: 0;
                        padding: 20px;
                        background-color: #f5f5f5;
                    }
                    .health-card {
                        width: 800px;
                        height: 500px;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        border-radius: 20px;
                        padding: 30px;
                        box-shadow: 0 10px 30px rgba(0,0,0,0.3);
                        color: white;
                        position: relative;
                        overflow: hidden;
                    }
                    .card-header {
                        text-align: center;
                        margin-bottom: 30px;
                        border-bottom: 2px solid rgba(255,255,255,0.3);
                        padding-bottom: 20px;
                    }
                    .card-title {
                        font-size: 28px;
                        font-weight: bold;
                        margin: 0;
                        text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
                    }
                    .card-subtitle {
                        font-size: 16px;
                        margin: 5px 0 0 0;
                        opacity: 0.9;
                    }
                    .card-content {
                        display: flex;
                        justify-content: space-between;
                        align-items: flex-start;
                    }
                    .medical-info {
                        flex: 1;
                        margin-right: 30px;
                    }
                    .info-section {
                        margin-bottom: 20px;
                    }
                    .info-label {
                        font-size: 14px;
                        font-weight: bold;
                        opacity: 0.8;
                        margin-bottom: 5px;
                    }
                    .info-value {
                        font-size: 18px;
                        font-weight: bold;
                        margin-bottom: 15px;
                    }
                    .qr-section {
                        text-align: center;
                        flex-shrink: 0;
                    }
                    .qr-code {
                        width: 150px;
                        height: 150px;
                        background: white;
                        border-radius: 10px;
                        padding: 10px;
                        margin-bottom: 10px;
                    }
                    .qr-code img {
                        width: 100%;
                        height: 100%;
                    }
                    .qr-text {
                        font-size: 12px;
                        opacity: 0.8;
                    }
                    .emergency-section {
                        background: rgba(255,255,255,0.1);
                        padding: 15px;
                        border-radius: 10px;
                        margin-top: 20px;
                    }
                    .emergency-title {
                        font-size: 16px;
                        font-weight: bold;
                        margin-bottom: 10px;
                        color: #ff6b6b;
                    }
                    .footer {
                        position: absolute;
                        bottom: 20px;
                        left: 30px;
                        right: 30px;
                        text-align: center;
                        font-size: 12px;
                        opacity: 0.7;
                        border-top: 1px solid rgba(255,255,255,0.3);
                        padding-top: 15px;
                    }
                </style>
            </head>
            <body>
                <div class="health-card">
                    <div class="card-header">
                        <h1 class="card-title">Emergency Health Card</h1>
                        <p class="card-subtitle">Medical Information & Emergency Contact</p>
                    </div>
                    
                    <div class="card-content">
                        <div class="medical-info">
                            <div class="info-section">
                                <div class="info-label">FULL NAME</div>
                                <div class="info-value">%s</div>
                            </div>
                            
                            <div class="info-section">
                                <div class="info-label">BLOOD GROUP</div>
                                <div class="info-value">%s</div>
                            </div>
                            
                            <div class="info-section">
                                <div class="info-label">AGE</div>
                                <div class="info-value">%d years</div>
                            </div>
                            
                            <div class="info-section">
                                <div class="info-label">GENDER</div>
                                <div class="info-value">%s</div>
                            </div>
                            
                            <div class="info-section" style="display: %s;">
                                <div class="info-label">KNOWN ALLERGIES</div>
                                <div class="info-value">%s</div>
                            </div>
                            
                            <div class="emergency-section">
                                <div class="emergency-title">🚨 EMERGENCY CONTACT</div>
                                <div class="info-label">Name: %s</div>
                                <div class="info-value">%s</div>
                            </div>
                        </div>
                        
                        <div class="qr-section">
                            <div class="qr-code">
                                <img src="data:image/png;base64,%s" alt="QR Code">
                            </div>
                            <div class="qr-text">Scan for digital health record</div>
                        </div>
                    </div>
                    
                    <div class="footer">
                        <p>Generated on %s | Health System - Emergency Medical Information</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                medicalInfo.getFullName(),
                medicalInfo.getBloodGroup(),
                medicalInfo.getAge(),
                medicalInfo.getGender(),
                medicalInfo.getKnownAllergies() != null && !medicalInfo.getKnownAllergies().isEmpty() ? "block" : "none",
                medicalInfo.getKnownAllergies() != null ? medicalInfo.getKnownAllergies() : "None",
                medicalInfo.getEmergencyContactName(),
                medicalInfo.getEmergencyContactNumber(),
                qrImageBase64,
                medicalInfo.getUpdatedAt().format(formatter)
            );
    }
} 