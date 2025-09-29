package com.health.repository;

import com.health.entity.QRInfo;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QRInfoRepository extends JpaRepository<QRInfo, Long> {

    /**
     * Find QR info by user
     * @param user the user to search for
     * @return Optional containing the QR info if found
     */
    Optional<QRInfo> findByUser(User user);

    /**
     * Find QR info by user ID
     * @param userId the user ID to search for
     * @return Optional containing the QR info if found
     */
    Optional<QRInfo> findByUserId(Long userId);

    /**
     * Check if QR info exists for user
     * @param user the user to check
     * @return true if QR info exists, false otherwise
     */
    boolean existsByUser(User user);

    /**
     * Check if QR info exists for user ID
     * @param userId the user ID to check
     * @return true if QR info exists, false otherwise
     */
    boolean existsByUserId(Long userId);

    /**
     * Delete QR info by user
     * @param user the user whose QR info should be deleted
     */
    void deleteByUser(User user);

    /**
     * Delete QR info by user ID
     * @param userId the user ID whose QR info should be deleted
     */
    void deleteByUserId(Long userId);
} 