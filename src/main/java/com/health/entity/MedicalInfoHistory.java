package com.health.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_info_history")
public class MedicalInfoHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "medical_info_id")
    private Long medicalInfoId;

    @Column(name = "action_type", nullable = false)
    private String actionType; // "CREATED", "UPDATED"

    @Column(name = "changed_fields", columnDefinition = "TEXT")
    private String changedFields; // JSON string of changed fields

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Default constructor
    public MedicalInfoHistory() {
    }

    // Constructor with fields
    public MedicalInfoHistory(User user, Long medicalInfoId, String actionType, String changedFields) {
        this.user = user;
        this.medicalInfoId = medicalInfoId;
        this.actionType = actionType;
        this.changedFields = changedFields;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getMedicalInfoId() {
        return medicalInfoId;
    }

    public void setMedicalInfoId(Long medicalInfoId) {
        this.medicalInfoId = medicalInfoId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getChangedFields() {
        return changedFields;
    }

    public void setChangedFields(String changedFields) {
        this.changedFields = changedFields;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "MedicalInfoHistory{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", medicalInfoId=" + medicalInfoId +
                ", actionType='" + actionType + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
} 