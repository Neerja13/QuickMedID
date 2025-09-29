package com.health.service;

import com.health.dto.HealthAnalyticsResponse;
import com.health.entity.MedicalInfo;
import com.health.entity.MedicalInfoHistory;
import com.health.entity.User;
import com.health.repository.MedicalInfoHistoryRepository;
import com.health.repository.MedicalInfoRepository;
import com.health.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HealthAnalyticsService {

    @Autowired
    private MedicalInfoHistoryRepository historyRepository;

    @Autowired
    private MedicalInfoRepository medicalInfoRepository;

    @Autowired
    private UserRepository userRepository;

    public HealthAnalyticsResponse.AnalyticsData getUserAnalytics(Long userId) {
        HealthAnalyticsResponse.AnalyticsData analyticsData = new HealthAnalyticsResponse.AnalyticsData();

        // Get user statistics
        analyticsData.setUserStats(getUserStats(userId));

        // Get monthly updates
        analyticsData.setMonthlyUpdates(getMonthlyUpdates(userId));

        // Get distribution data
        analyticsData.setAllergyDistribution(getAllergyDistribution());
        analyticsData.setChronicConditionDistribution(getChronicConditionDistribution());
        analyticsData.setBloodGroupDistribution(getBloodGroupDistribution());

        // Get personalized reminders
        analyticsData.setReminders(generateReminders(userId));

        return analyticsData;
    }

    private HealthAnalyticsResponse.UserStats getUserStats(Long userId) {
        HealthAnalyticsResponse.UserStats stats = new HealthAnalyticsResponse.UserStats();

        // Count total updates
        long totalUpdates = historyRepository.countByUserId(userId);
        stats.setTotalUpdates((int) totalUpdates);

        // Get latest update
        MedicalInfoHistory latestUpdate = historyRepository.findFirstByUserIdOrderByCreatedAtDesc(userId);
        if (latestUpdate != null) {
            stats.setLastUpdated(latestUpdate.getCreatedAt());
        }

        // Get first creation
        MedicalInfoHistory firstCreation = historyRepository.findFirstByUserIdOrderByCreatedAtAsc(userId);
        if (firstCreation != null) {
            stats.setFirstCreated(firstCreation.getCreatedAt());
        }

        // Get medical info for last updated field
        Optional<MedicalInfo> medicalInfoOpt = medicalInfoRepository.findByUserId(userId);
        if (medicalInfoOpt.isPresent()) {
            stats.setLastUpdatedField("Medical Information");
        }

        return stats;
    }

    private List<HealthAnalyticsResponse.MonthlyUpdate> getMonthlyUpdates(Long userId) {
        LocalDateTime startDate = LocalDateTime.now().minusMonths(12);
        List<Object[]> monthlyData = historyRepository.getMonthlyUpdateCounts(userId, startDate);

        List<HealthAnalyticsResponse.MonthlyUpdate> monthlyUpdates = new ArrayList<>();

        // Create a map of all months in the last 12 months
        Map<String, Integer> monthMap = new LinkedHashMap<>();
        for (int i = 11; i >= 0; i--) {
            LocalDateTime month = LocalDateTime.now().minusMonths(i);
            String monthKey = month.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            monthMap.put(monthKey, 0);
        }

        // Fill in actual data
        for (Object[] data : monthlyData) {
            String month = (String) data[0];
            Long count = (Long) data[1];
            monthMap.put(month, count.intValue());
        }

        // Convert to MonthlyUpdate objects
        for (Map.Entry<String, Integer> entry : monthMap.entrySet()) {
            monthlyUpdates.add(new HealthAnalyticsResponse.MonthlyUpdate(entry.getKey(), entry.getValue()));
        }

        return monthlyUpdates;
    }

    public Map<String, Integer> getAllergyDistribution() {
        List<MedicalInfo> allMedicalInfo = medicalInfoRepository.findAll();
        Map<String, Integer> allergyCount = new HashMap<>();

        for (MedicalInfo info : allMedicalInfo) {
            if (info.getKnownAllergies() != null && !info.getKnownAllergies().trim().isEmpty()) {
                String[] allergies = info.getKnownAllergies().split(",");
                for (String allergy : allergies) {
                    String cleanAllergy = allergy.trim().toLowerCase();
                    if (!cleanAllergy.isEmpty()) {
                        allergyCount.put(cleanAllergy, allergyCount.getOrDefault(cleanAllergy, 0) + 1);
                    }
                }
            }
        }

        return allergyCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    public Map<String, Integer> getChronicConditionDistribution() {
        List<MedicalInfo> allMedicalInfo = medicalInfoRepository.findAll();
        Map<String, Integer> conditionCount = new HashMap<>();

        for (MedicalInfo info : allMedicalInfo) {
            if (info.getChronicConditions() != null && !info.getChronicConditions().trim().isEmpty()) {
                String[] conditions = info.getChronicConditions().split(",");
                for (String condition : conditions) {
                    String cleanCondition = condition.trim().toLowerCase();
                    if (!cleanCondition.isEmpty()) {
                        conditionCount.put(cleanCondition, conditionCount.getOrDefault(cleanCondition, 0) + 1);
                    }
                }
            }
        }

        return conditionCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    public Map<String, Integer> getBloodGroupDistribution() {
        List<MedicalInfo> allMedicalInfo = medicalInfoRepository.findAll();
        Map<String, Integer> bloodGroupCount = new HashMap<>();

        for (MedicalInfo info : allMedicalInfo) {
            if (info.getBloodGroup() != null && !info.getBloodGroup().trim().isEmpty()) {
                String bloodGroup = info.getBloodGroup().trim();
                bloodGroupCount.put(bloodGroup, bloodGroupCount.getOrDefault(bloodGroup, 0) + 1);
            }
        }

        return bloodGroupCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    private List<HealthAnalyticsResponse.Reminder> generateReminders(Long userId) {
        List<HealthAnalyticsResponse.Reminder> reminders = new ArrayList<>();

        Optional<MedicalInfo> medicalInfoOpt = medicalInfoRepository.findByUserId(userId);
        MedicalInfoHistory latestUpdate = historyRepository.findFirstByUserIdOrderByCreatedAtDesc(userId);

        if (!medicalInfoOpt.isPresent()) {
            reminders.add(new HealthAnalyticsResponse.Reminder(
                "NO_MEDICAL_INFO",
                "You haven't added your medical information yet. Please fill out your medical form.",
                "warning"
            ));
            return reminders;
        }

        // Check last update time
        if (latestUpdate != null) {
            LocalDateTime lastUpdate = latestUpdate.getCreatedAt();
            LocalDateTime now = LocalDateTime.now();
            long monthsSinceUpdate = java.time.temporal.ChronoUnit.MONTHS.between(lastUpdate, now);

            if (monthsSinceUpdate >= 6) {
                reminders.add(new HealthAnalyticsResponse.Reminder(
                    "UPDATE_REMINDER",
                    "You haven't updated your health information in " + monthsSinceUpdate + " months. Consider reviewing your medical details.",
                    monthsSinceUpdate >= 12 ? "danger" : "warning"
                ));
            }
        }

        // Check emergency contact age
        MedicalInfo medicalInfo = medicalInfoOpt.get();
        if (medicalInfo.getEmergencyContactName() != null) {
            // This would need more sophisticated logic to track when emergency contact was last changed
            // For now, we'll add a general reminder
            reminders.add(new HealthAnalyticsResponse.Reminder(
                "EMERGENCY_CONTACT",
                "Please ensure your emergency contact information is current and accurate.",
                "info"
            ));
        }

        // Check for missing important information
        if (medicalInfo.getKnownAllergies() == null || medicalInfo.getKnownAllergies().trim().isEmpty()) {
            reminders.add(new HealthAnalyticsResponse.Reminder(
                "ALLERGIES",
                "Consider adding information about any known allergies for better emergency care.",
                "info"
            ));
        }

        if (medicalInfo.getChronicConditions() == null || medicalInfo.getChronicConditions().trim().isEmpty()) {
            reminders.add(new HealthAnalyticsResponse.Reminder(
                "CHRONIC_CONDITIONS",
                "If you have any chronic conditions, please add them to your medical profile.",
                "info"
            ));
        }

        return reminders;
    }

    public void logMedicalInfoUpdate(User user, Long medicalInfoId, String actionType, String changedFields) {
        MedicalInfoHistory history = new MedicalInfoHistory(user, medicalInfoId, actionType, changedFields);
        historyRepository.save(history);
    }

    public void logMedicalInfoCreation(User user, Long medicalInfoId) {
        logMedicalInfoUpdate(user, medicalInfoId, "CREATED", "Initial medical information creation");
    }

    public void logMedicalInfoModification(User user, Long medicalInfoId, String changedFields) {
        logMedicalInfoUpdate(user, medicalInfoId, "UPDATED", changedFields);
    }
} 