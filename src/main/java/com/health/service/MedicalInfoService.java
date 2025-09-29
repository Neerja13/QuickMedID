package com.health.service;

import com.health.dto.MedicalInfoRequest;
import com.health.entity.MedicalInfo;
import com.health.entity.User;
import com.health.repository.MedicalInfoRepository;
import com.health.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MedicalInfoService {

    @Autowired
    private MedicalInfoRepository medicalInfoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HealthAnalyticsService analyticsService;

    /**
     * Save or update medical information for a user
     * @param userId the user ID
     * @param request the medical information request
     * @return the saved medical information
     */
    public MedicalInfo saveMedicalInfo(Long userId, MedicalInfoRequest request) {
        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Validate request data
        validateMedicalInfoRequest(request);

        // Check if medical info already exists for this user
        Optional<MedicalInfo> existingMedicalInfo = medicalInfoRepository.findByUser(user);
        
        MedicalInfo medicalInfo;
        boolean isNewRecord = false;
        if (existingMedicalInfo.isPresent()) {
            // Update existing medical info
            medicalInfo = existingMedicalInfo.get();
        } else {
            // Create new medical info
            medicalInfo = new MedicalInfo();
            medicalInfo.setUser(user);
            isNewRecord = true;
        }

        // Update fields
        medicalInfo.setFullName(request.getFullName().trim());
        medicalInfo.setAge(request.getAge());
        medicalInfo.setGender(request.getGender());
        medicalInfo.setBloodGroup(request.getBloodGroup());
        medicalInfo.setKnownAllergies(request.getKnownAllergies() != null ? request.getKnownAllergies().trim() : null);
        medicalInfo.setChronicConditions(request.getChronicConditions() != null ? request.getChronicConditions().trim() : null);
        medicalInfo.setMedications(request.getMedications() != null ? request.getMedications().trim() : null);
        medicalInfo.setEmergencyContactName(request.getEmergencyContactName().trim());
        medicalInfo.setEmergencyContactNumber(request.getEmergencyContactNumber().trim());

        MedicalInfo savedMedicalInfo = medicalInfoRepository.save(medicalInfo);

        // Log the medical info update for analytics
        if (isNewRecord) {
            analyticsService.logMedicalInfoCreation(user, savedMedicalInfo.getId());
        } else {
            analyticsService.logMedicalInfoModification(user, savedMedicalInfo.getId(), "Medical information updated");
        }

        return savedMedicalInfo;
    }

    /**
     * Get medical information for a user
     * @param userId the user ID
     * @return Optional containing the medical information if found
     */
    public Optional<MedicalInfo> getMedicalInfoByUserId(Long userId) {
        return medicalInfoRepository.findByUserId(userId);
    }

    /**
     * Check if medical information exists for a user
     * @param userId the user ID
     * @return true if medical information exists, false otherwise
     */
    public boolean hasMedicalInfo(Long userId) {
        return medicalInfoRepository.existsByUserId(userId);
    }

    /**
     * Delete medical information for a user
     * @param userId the user ID
     */
    public void deleteMedicalInfo(Long userId) {
        Optional<MedicalInfo> medicalInfo = medicalInfoRepository.findByUserId(userId);
        medicalInfo.ifPresent(medicalInfoRepository::delete);
    }

    /**
     * Validate medical information request
     * @param request the medical information request
     * @throws RuntimeException if validation fails
     */
    private void validateMedicalInfoRequest(MedicalInfoRequest request) {
        // Validate full name
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new RuntimeException("Full name is required");
        }
        if (request.getFullName().trim().length() < 2) {
            throw new RuntimeException("Full name must be at least 2 characters long");
        }
        if (request.getFullName().trim().length() > 100) {
            throw new RuntimeException("Full name must be less than 100 characters");
        }

        // Validate age
        if (request.getAge() == null) {
            throw new RuntimeException("Age is required");
        }
        if (request.getAge() < 1 || request.getAge() > 150) {
            throw new RuntimeException("Age must be between 1 and 150");
        }

        // Validate gender
        if (request.getGender() == null || request.getGender().trim().isEmpty()) {
            throw new RuntimeException("Gender is required");
        }
        String validGenders = "Male,Female,Other,Prefer not to say";
        if (!validGenders.contains(request.getGender())) {
            throw new RuntimeException("Invalid gender selection");
        }

        // Validate blood group
        if (request.getBloodGroup() == null || request.getBloodGroup().trim().isEmpty()) {
            throw new RuntimeException("Blood group is required");
        }
        String validBloodGroups = "A+,A-,B+,B-,AB+,AB-,O+,O-,Unknown";
        if (!validBloodGroups.contains(request.getBloodGroup())) {
            throw new RuntimeException("Invalid blood group selection");
        }

        // Validate emergency contact name
        if (request.getEmergencyContactName() == null || request.getEmergencyContactName().trim().isEmpty()) {
            throw new RuntimeException("Emergency contact name is required");
        }
        if (request.getEmergencyContactName().trim().length() < 2) {
            throw new RuntimeException("Emergency contact name must be at least 2 characters long");
        }

        // Validate emergency contact number
        if (request.getEmergencyContactNumber() == null || request.getEmergencyContactNumber().trim().isEmpty()) {
            throw new RuntimeException("Emergency contact number is required");
        }
        String phoneNumber = request.getEmergencyContactNumber().trim();
        if (!phoneNumber.matches("^[+]?[0-9]{10,15}$")) {
            throw new RuntimeException("Emergency contact number must be a valid phone number (10-15 digits)");
        }

        // Validate optional fields length
        if (request.getKnownAllergies() != null && request.getKnownAllergies().trim().length() > 500) {
            throw new RuntimeException("Known allergies must be less than 500 characters");
        }
        if (request.getChronicConditions() != null && request.getChronicConditions().trim().length() > 500) {
            throw new RuntimeException("Chronic conditions must be less than 500 characters");
        }
        if (request.getMedications() != null && request.getMedications().trim().length() > 500) {
            throw new RuntimeException("Medications must be less than 500 characters");
        }
    }
} 