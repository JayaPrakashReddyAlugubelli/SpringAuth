package com.auth.system.repository;

import com.auth.system.model.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

@Repository
public interface OtpRepository extends JpaRepository<OtpCode, Long> {
    Optional<OtpCode> findByUserIdAndOtpCodeAndExpiryTimeAfter(Long userId, String otpCode, LocalDateTime now);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM OtpCode o WHERE o.userId = ?1")
    void deleteByUserId(Long userId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM OtpCode o WHERE o.expiryTime < ?1")
    void deleteExpiredOtps(LocalDateTime now);
    
    // Debug method to get all OTPs
    @Query("SELECT o FROM OtpCode o ORDER BY o.userId")
    List<OtpCode> findAllOtps();
} 