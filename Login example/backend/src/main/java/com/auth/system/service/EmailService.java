package com.auth.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class EmailService {
    
    private static final Logger logger = LogManager.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String to, String otp) {
        logger.info("Starting to send OTP email to: {}", to);
        logger.debug("OTP code to send: {}", otp);
        
        // TEMPORARY: Log OTP instead of sending email (for testing)
        logger.info("=== OTP FOR TESTING === OTP: {} === EMAIL: {} ===", otp, to);
        logger.info("In production, this OTP would be sent via email to: {}", to);
        
        // Uncomment the following code when email is properly configured
        /*
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Your Login OTP");
            message.setText("Your OTP for login is: " + otp + "\n\nThis OTP will expire in 5 minutes.\n\nIf you didn't request this, please ignore this email.");
            
            logger.debug("Email message prepared. Sending email...");
            mailSender.send(message);
            logger.info("OTP email sent successfully to: {}", to);
            
        } catch (Exception e) {
            logger.error("Failed to send OTP email to {}: {}", to, e.getMessage());
            logger.error("Email sending error details: ", e);
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage(), e);
        }
        */
    }
} 