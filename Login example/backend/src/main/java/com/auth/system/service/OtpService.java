package com.auth.system.service;

import com.auth.system.model.OtpCode;
import com.auth.system.model.User;
import com.auth.system.repository.OtpRepository;
import com.auth.system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.List;

@Service
public class OtpService {
    
    private static final Logger logger = LogManager.getLogger(OtpService.class);

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // 6-digit OTP
        String otpString = String.valueOf(otp);
        logger.debug("Generated OTP: {}", otpString);
        return otpString;
    }

    @Transactional
    public void generateAndSendOtp(String username) {
        logger.info("Generating and sending OTP for username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        logger.info("Found user: {} (ID: {}) with email: {}", username, user.getId(), user.getEmail());

        // Delete any existing OTP for this user
        otpRepository.deleteByUserId(user.getId());
        logger.info("Deleted existing OTP for user ID: {}", user.getId());

        // Generate new OTP
        String otpCode = generateOtp();
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5); // 5 minutes expiry

        // Save OTP to database
        OtpCode otp = new OtpCode();
        otp.setUserId(user.getId());
        otp.setOtpCode(otpCode);
        otp.setExpiryTime(expiryTime);
        OtpCode savedOtp = otpRepository.save(otp);
        logger.info("Saved OTP to database - ID: {}, User ID: {}, OTP: {}, Expiry: {}", 
            savedOtp.getId(), savedOtp.getUserId(), savedOtp.getOtpCode(), savedOtp.getExpiryTime());
        
        // Log all OTPs after saving
        logAllOtps();

        // Send OTP via email (this might cause transaction rollback if it fails)
        logger.info("Attempting to send OTP via email to: {}", user.getEmail());
        try {
            emailService.sendOtpEmail(user.getEmail(), otpCode);
            logger.info("OTP sent via email to: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Failed to send OTP email to {}: {}", user.getEmail(), e.getMessage());
            // Don't re-throw here to prevent transaction rollback
            logger.warn("Email failed but OTP was saved to database");
        }
    }

    @Transactional
    public boolean verifyOtp(String username, String otpCode) {
        logger.info("Verifying OTP for username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<OtpCode> otp = otpRepository.findByUserIdAndOtpCodeAndExpiryTimeAfter(
                user.getId(), otpCode, LocalDateTime.now());

        if (otp.isPresent()) {
            // Delete the used OTP
            otpRepository.delete(otp.get());
            logger.info("OTP verification successful for username: {}", username);
            return true;
        }

        logger.warn("OTP verification failed for username: {} - Invalid or expired OTP", username);
        return false;
    }

    @Transactional
    public void cleanupExpiredOtps() {
        logger.info("Starting cleanup of expired OTPs");
        otpRepository.deleteExpiredOtps(LocalDateTime.now());
        logger.info("Cleanup of expired OTPs completed");
    }
    
    // Debug method to log all OTPs in database
    public void logAllOtps() {
        logger.info("=== DEBUG: All OTPs in Database ===");
        List<OtpCode> allOtps = otpRepository.findAllOtps();
        if (allOtps.isEmpty()) {
            logger.info("No OTPs found in database");
        } else {
            for (OtpCode otp : allOtps) {
                logger.info("OTP ID: {}, User ID: {}, OTP Code: {}, Expiry: {}", 
                    otp.getId(), otp.getUserId(), otp.getOtpCode(), otp.getExpiryTime());
            }
        }
        logger.info("=== END DEBUG ===");
    }
} 