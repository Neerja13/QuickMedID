package com.health.controller;

import com.health.entity.MedicalInfo;
import com.health.entity.User;
import com.health.service.MedicalInfoService;
import com.health.service.QRCodeService;
import com.health.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private MedicalInfoService medicalInfoService;

    @Autowired
    private QRCodeService qrCodeService;

    /**
     * Dashboard page - shows after successful login
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        // Get user from session
        Long userId = (Long) session.getAttribute("userId");
        
        User user;
        if (userId == null) {
            // For demo purposes, use the first user in the database
            // In production, this should redirect to login
            user = userService.getUserByEmail("test@example.com");
            if (user == null) {
                // If no user exists, create a demo user
                user = createDemoUser();
            }
            userId = user.getId();
            // Set session for demo purposes
            session.setAttribute("userId", userId);
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());
        } else {
            user = userService.getUserById(userId);
            if (user == null) {
                return "redirect:/";
            }
        }

        // Check if user has medical info
        Optional<MedicalInfo> medicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);

        model.addAttribute("user", user);
        model.addAttribute("hasMedicalInfo", medicalInfo.isPresent());
        model.addAttribute("medicalInfo", medicalInfo.orElse(null));

        return "dashboard";
    }

    /**
     * Medical form page
     */
    @GetMapping("/medical-form")
    public String medicalForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        User user;
        if (userId == null) {
            // For demo purposes, use the first user in the database
            user = userService.getUserByEmail("test@example.com");
            if (user == null) {
                user = createDemoUser();
            }
            userId = user.getId();
            session.setAttribute("userId", userId);
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());
        } else {
            user = userService.getUserById(userId);
            if (user == null) {
                return "redirect:/";
            }
        }

        // Check if user already has medical info
        Optional<MedicalInfo> existingMedicalInfo = medicalInfoService.getMedicalInfoByUserId(userId);
        
        if (existingMedicalInfo.isPresent()) {
            // Pre-populate form with existing data
            MedicalInfo medicalInfo = existingMedicalInfo.get();
            model.addAttribute("medicalInfo", medicalInfo);
            model.addAttribute("isUpdate", true);
        } else {
            model.addAttribute("isUpdate", false);
        }

        return "medical-form";
    }

    /**
     * Handle medical form submission
     */
    @PostMapping("/submit-medical-info")
    public String submitMedicalInfo(HttpSession session, 
                                   @RequestParam String fullName,
                                   @RequestParam Integer age,
                                   @RequestParam String gender,
                                   @RequestParam String bloodGroup,
                                   @RequestParam(required = false) String knownAllergies,
                                   @RequestParam(required = false) String chronicConditions,
                                   @RequestParam(required = false) String medications,
                                   @RequestParam String emergencyContactName,
                                   @RequestParam String emergencyContactNumber,
                                   RedirectAttributes redirectAttributes) {
        
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            // For demo purposes, use the first user in the database
            User user = userService.getUserByEmail("test@example.com");
            if (user == null) {
                user = createDemoUser();
            }
            userId = user.getId();
            session.setAttribute("userId", userId);
        }

        try {
            // Basic client-side validation
            if (fullName == null || fullName.trim().isEmpty()) {
                throw new RuntimeException("Full name is required");
            }
            if (age == null || age < 1 || age > 150) {
                throw new RuntimeException("Age must be between 1 and 150");
            }
            if (gender == null || gender.trim().isEmpty()) {
                throw new RuntimeException("Gender is required");
            }
            if (bloodGroup == null || bloodGroup.trim().isEmpty()) {
                throw new RuntimeException("Blood group is required");
            }
            if (emergencyContactName == null || emergencyContactName.trim().isEmpty()) {
                throw new RuntimeException("Emergency contact name is required");
            }
            if (emergencyContactNumber == null || emergencyContactNumber.trim().isEmpty()) {
                throw new RuntimeException("Emergency contact number is required");
            }

            // Create MedicalInfoRequest object
            com.health.dto.MedicalInfoRequest request = new com.health.dto.MedicalInfoRequest(
                    fullName.trim(), age, gender.trim(), bloodGroup.trim(), 
                    knownAllergies != null ? knownAllergies.trim() : null, 
                    chronicConditions != null ? chronicConditions.trim() : null, 
                    medications != null ? medications.trim() : null, 
                    emergencyContactName.trim(), emergencyContactNumber.trim()
            );

            // Save medical info
            MedicalInfo savedMedicalInfo = medicalInfoService.saveMedicalInfo(userId, request);

            // Generate QR code for the user
            User user = userService.getUserById(userId);
            qrCodeService.generateQRCode(user);

            redirectAttributes.addFlashAttribute("successMessage", 
                    "Medical information saved successfully! Your health profile has been updated and QR code generated.");

        } catch (RuntimeException e) {
            // Handle validation errors
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Validation Error: " + e.getMessage());
            
            // Add form data back to model for re-population
            redirectAttributes.addFlashAttribute("formData", new FormData(
                    fullName, age, gender, bloodGroup, knownAllergies, 
                    chronicConditions, medications, emergencyContactName, emergencyContactNumber
            ));
            
            return "redirect:/medical-form";
            
        } catch (Exception e) {
            // Handle other errors
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Error saving medical information: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    /**
     * Logout functionality
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    /**
     * Create a demo user for testing purposes
     */
    private User createDemoUser() {
        // For demo purposes, we'll use a simple approach
        // In a real application, you would use proper user registration
        User demoUser = new User();
        demoUser.setName("Demo User");
        demoUser.setEmail("test@example.com");
        demoUser.setPassword("$2a$10$dummy.hash.for.demo.user");
        
        // Note: This is just for demo purposes
        // In a real application, you would save this to the database
        // For now, we'll return a user with ID 1 for demo purposes
        demoUser.setId(1L);
        
        return demoUser;
    }

    /**
     * Helper class to hold form data for re-population
     */
    public static class FormData {
        private String fullName;
        private Integer age;
        private String gender;
        private String bloodGroup;
        private String knownAllergies;
        private String chronicConditions;
        private String medications;
        private String emergencyContactName;
        private String emergencyContactNumber;

        public FormData(String fullName, Integer age, String gender, String bloodGroup,
                       String knownAllergies, String chronicConditions, String medications,
                       String emergencyContactName, String emergencyContactNumber) {
            this.fullName = fullName;
            this.age = age;
            this.gender = gender;
            this.bloodGroup = bloodGroup;
            this.knownAllergies = knownAllergies;
            this.chronicConditions = chronicConditions;
            this.medications = medications;
            this.emergencyContactName = emergencyContactName;
            this.emergencyContactNumber = emergencyContactNumber;
        }

        // Getters
        public String getFullName() { return fullName; }
        public Integer getAge() { return age; }
        public String getGender() { return gender; }
        public String getBloodGroup() { return bloodGroup; }
        public String getKnownAllergies() { return knownAllergies; }
        public String getChronicConditions() { return chronicConditions; }
        public String getMedications() { return medications; }
        public String getEmergencyContactName() { return emergencyContactName; }
        public String getEmergencyContactNumber() { return emergencyContactNumber; }
    }
} 