package com.health.repository;

import com.health.entity.MedicalInfo;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicalInfoRepository extends JpaRepository<MedicalInfo, Long> {

    /**
     * Find medical info by user
     * @param user the user to search for
     * @return Optional containing the medical info if found
     */
    Optional<MedicalInfo> findByUser(User user);

    /**
     * Find medical info by user ID
     * @param userId the user ID to search for
     * @return Optional containing the medical info if found
     */
    Optional<MedicalInfo> findByUserId(Long userId);

    /**
     * Check if medical info exists for user
     * @param user the user to check
     * @return true if medical info exists, false otherwise
     */
    boolean existsByUser(User user);

    /**
     * Check if medical info exists for user ID
     * @param userId the user ID to check
     * @return true if medical info exists, false otherwise
     */
    boolean existsByUserId(Long userId);
} 