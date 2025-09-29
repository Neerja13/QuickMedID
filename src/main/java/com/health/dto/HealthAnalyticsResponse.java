package com.health.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class HealthAnalyticsResponse {
    private boolean success;
    private String message;
    private AnalyticsData data;
    private String timestamp;

    public HealthAnalyticsResponse() {
    }

    public HealthAnalyticsResponse(boolean success, String message, AnalyticsData data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now().toString();
    }

    public static HealthAnalyticsResponse success(String message, AnalyticsData data) {
        return new HealthAnalyticsResponse(true, message, data);
    }

    public static HealthAnalyticsResponse error(String message) {
        return new HealthAnalyticsResponse(false, message, null);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public AnalyticsData getData() {
        return data;
    }

    public void setData(AnalyticsData data) {
        this.data = data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    // Inner class for analytics data
    public static class AnalyticsData {
        private UserStats userStats;
        private List<MonthlyUpdate> monthlyUpdates;
        private Map<String, Integer> allergyDistribution;
        private Map<String, Integer> chronicConditionDistribution;
        private Map<String, Integer> bloodGroupDistribution;
        private List<Reminder> reminders;

        public AnalyticsData() {
        }

        // Getters and Setters
        public UserStats getUserStats() {
            return userStats;
        }

        public void setUserStats(UserStats userStats) {
            this.userStats = userStats;
        }

        public List<MonthlyUpdate> getMonthlyUpdates() {
            return monthlyUpdates;
        }

        public void setMonthlyUpdates(List<MonthlyUpdate> monthlyUpdates) {
            this.monthlyUpdates = monthlyUpdates;
        }

        public Map<String, Integer> getAllergyDistribution() {
            return allergyDistribution;
        }

        public void setAllergyDistribution(Map<String, Integer> allergyDistribution) {
            this.allergyDistribution = allergyDistribution;
        }

        public Map<String, Integer> getChronicConditionDistribution() {
            return chronicConditionDistribution;
        }

        public void setChronicConditionDistribution(Map<String, Integer> chronicConditionDistribution) {
            this.chronicConditionDistribution = chronicConditionDistribution;
        }

        public Map<String, Integer> getBloodGroupDistribution() {
            return bloodGroupDistribution;
        }

        public void setBloodGroupDistribution(Map<String, Integer> bloodGroupDistribution) {
            this.bloodGroupDistribution = bloodGroupDistribution;
        }

        public List<Reminder> getReminders() {
            return reminders;
        }

        public void setReminders(List<Reminder> reminders) {
            this.reminders = reminders;
        }
    }

    // Inner class for user statistics
    public static class UserStats {
        private int totalUpdates;
        private LocalDateTime lastUpdated;
        private LocalDateTime firstCreated;
        private String lastUpdatedField;

        public UserStats() {
        }

        // Getters and Setters
        public int getTotalUpdates() {
            return totalUpdates;
        }

        public void setTotalUpdates(int totalUpdates) {
            this.totalUpdates = totalUpdates;
        }

        public LocalDateTime getLastUpdated() {
            return lastUpdated;
        }

        public void setLastUpdated(LocalDateTime lastUpdated) {
            this.lastUpdated = lastUpdated;
        }

        public LocalDateTime getFirstCreated() {
            return firstCreated;
        }

        public void setFirstCreated(LocalDateTime firstCreated) {
            this.firstCreated = firstCreated;
        }

        public String getLastUpdatedField() {
            return lastUpdatedField;
        }

        public void setLastUpdatedField(String lastUpdatedField) {
            this.lastUpdatedField = lastUpdatedField;
        }
    }

    // Inner class for monthly update data
    public static class MonthlyUpdate {
        private String month;
        private int updateCount;

        public MonthlyUpdate() {
        }

        public MonthlyUpdate(String month, int updateCount) {
            this.month = month;
            this.updateCount = updateCount;
        }

        // Getters and Setters
        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public int getUpdateCount() {
            return updateCount;
        }

        public void setUpdateCount(int updateCount) {
            this.updateCount = updateCount;
        }
    }

    // Inner class for reminders
    public static class Reminder {
        private String type;
        private String message;
        private String severity; // "info", "warning", "danger"

        public Reminder() {
        }

        public Reminder(String type, String message, String severity) {
            this.type = type;
            this.message = message;
            this.severity = severity;
        }

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getSeverity() {
            return severity;
        }

        public void setSeverity(String severity) {
            this.severity = severity;
        }
    }
} 