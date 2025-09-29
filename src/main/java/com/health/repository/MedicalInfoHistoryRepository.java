package com.health.repository;

import com.health.entity.MedicalInfoHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalInfoHistoryRepository extends JpaRepository<MedicalInfoHistory, Long> {

    // Find all history records for a user
    List<MedicalInfoHistory> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Count total updates for a user
    long countByUserId(Long userId);

    // Find updates within a date range
    List<MedicalInfoHistory> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            Long userId, LocalDateTime startDate, LocalDateTime endDate);

    // Get monthly update counts for the last 12 months
    @Query("SELECT DATE_FORMAT(h.createdAt, '%Y-%m') as month, COUNT(h) as count " +
           "FROM MedicalInfoHistory h " +
           "WHERE h.user.id = :userId " +
           "AND h.createdAt >= :startDate " +
           "GROUP BY DATE_FORMAT(h.createdAt, '%Y-%m') " +
           "ORDER BY month")
    List<Object[]> getMonthlyUpdateCounts(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate);

    // Get the latest update for a user
    MedicalInfoHistory findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    // Get the first creation for a user
    MedicalInfoHistory findFirstByUserIdOrderByCreatedAtAsc(Long userId);

    // Get updates by action type
    List<MedicalInfoHistory> findByUserIdAndActionTypeOrderByCreatedAtDesc(Long userId, String actionType);

    // Check if user has any history
    boolean existsByUserId(Long userId);
} 