package com.health.controller;

import com.health.entity.MedicalInfo;
import com.health.entity.QRInfo;
import com.health.entity.User;
import com.health.service.MedicalInfoService;
import com.health.service.PDFService;
import com.health.service.QRCodeService;
import com.health.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class HealthCardController {

    @Autowired
    private UserService userService;

    @Autowired
    private MedicalInfoService medicalInfoService;

    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private PDFService pdfService;

    /**
     * Display health card page
     */
    @GetMapping("/health-card")
    public String healthCard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/";
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            return "redirect:/";
        }

        Optional<MedicalInfo> medicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);
        if (medicalInfo.isEmpty()) {
            return "redirect:/medical-form";
        }

        // Get or generate QR code
        Optional<QRInfo> qrInfo = qrCodeService.getQRInfoByUserId(userId);
        if (qrInfo.isEmpty()) {
            qrInfo = Optional.of(qrCodeService.generateQRCode(user));
        }

        model.addAttribute("user", user);
        model.addAttribute("medicalInfo", medicalInfo.get());
        model.addAttribute("qrInfo", qrInfo.get());

        return "health-card";
    }

    /**
     * Download health card as PDF
     */
    @GetMapping("/download-health-card")
    public ResponseEntity<ByteArrayResource> downloadHealthCard(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Optional<MedicalInfo> medicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);
        if (medicalInfo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try {
            byte[] pdfBytes = pdfService.generateHealthCardPDF(user, medicalInfo.get());
            
            ByteArrayResource resource = new ByteArrayResource(pdfBytes);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"health-card-" + user.getName().replace(" ", "-") + ".pdf\"");
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Download health card as PNG image
     */
    @GetMapping("/download-health-card-png")
    public ResponseEntity<ByteArrayResource> downloadHealthCardPNG(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Optional<MedicalInfo> medicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);
        if (medicalInfo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        try {
            byte[] pngBytes = pdfService.generateHealthCardPNG(user, medicalInfo.get());
            
            ByteArrayResource resource = new ByteArrayResource(pngBytes);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"health-card-" + user.getName().replace(" ", "-") + ".png\"");
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.IMAGE_PNG)
                    .contentLength(pngBytes.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Public health information endpoint (accessed via QR code)
     */
    @GetMapping("/user/health/{userId}")
    public String publicHealthInfo(@PathVariable Long userId, Model model) {
        User user = userService.getUserById(userId);
        if (user == null) {
            return "error/404";
        }

        Optional<MedicalInfo> medicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);
        if (medicalInfo.isEmpty()) {
            return "error/404";
        }

        Optional<QRInfo> qrInfo = qrCodeService.getQRInfoByUserId(userId);

        model.addAttribute("user", user);
        model.addAttribute("medicalInfo", medicalInfo.get());
        model.addAttribute("qrInfo", qrInfo.orElse(null));
        model.addAttribute("isPublic", true);

        return "health-card";
    }

    /**
     * Serve QR code image
     */
    @GetMapping("/qr-code/{userId}")
    public ResponseEntity<ByteArrayResource> getQRCode(@PathVariable Long userId) {
        Optional<QRInfo> qrInfo = qrCodeService.getQRInfoByUserId(userId);
        if (qrInfo.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] qrImageBytes = qrCodeService.getQRCodeAsBytes(qrInfo.get().getQrPath());
            
            ByteArrayResource resource = new ByteArrayResource(qrImageBytes);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.IMAGE_PNG)
                    .contentLength(qrImageBytes.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
} 