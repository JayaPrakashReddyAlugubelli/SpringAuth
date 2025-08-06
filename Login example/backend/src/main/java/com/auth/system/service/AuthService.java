package com.auth.system.service;

import com.auth.system.dto.JwtResponse;
import com.auth.system.dto.LoginRequest;
import com.auth.system.dto.RegisterRequest;
import com.auth.system.model.User;
import com.auth.system.repository.UserRepository;
import com.auth.system.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class AuthService {
    
    private static final Logger logger = LogManager.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private OtpService otpService;

    @Transactional
    public void register(RegisterRequest request) {
        logger.info("Starting user registration for username: {}", request.getUsername());
        
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Registration failed: Username already exists: {}", request.getUsername());
            throw new RuntimeException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed: Email already exists: {}", request.getEmail());
            throw new RuntimeException("Email already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
        logger.info("User registered successfully: {}", request.getUsername());
    }

    @Transactional
    public void login(LoginRequest request) {
        logger.info("Starting login process for username: {}", request.getUsername());
        
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            // Generate and send OTP
            otpService.generateAndSendOtp(request.getUsername());
            logger.info("Login successful, OTP sent for username: {}", request.getUsername());
        } catch (Exception e) {
            logger.error("Login failed for username: {} - Error: {}", request.getUsername(), e.getMessage());
            throw e;
        }
    }

    @Transactional
    public JwtResponse verifyOtp(String username, String otp) {
        logger.info("Starting OTP verification for username: {}", username);
        
        // Verify OTP
        if (!otpService.verifyOtp(username, otp)) {
            logger.warn("OTP verification failed for username: {} - Invalid or expired OTP", username);
            throw new RuntimeException("Invalid or expired OTP");
        }

        // Get user details
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate JWT token
        String token = jwtUtils.generateToken(username);
        logger.info("OTP verification successful, JWT token generated for username: {}", username);

        // Return JWT response
        return new JwtResponse(token, "Bearer", user.getUsername(), user.getEmail());
    }

    @Transactional
    public void resendOtp(String username) {
        logger.info("Starting OTP resend for username: {}", username);
        
        // Check if user exists
        if (!userRepository.existsByUsername(username)) {
            logger.warn("OTP resend failed: User not found: {}", username);
            throw new RuntimeException("User not found");
        }

        // Generate and send new OTP
        otpService.generateAndSendOtp(username);
        logger.info("OTP resend successful for username: {}", username);
    }

    public boolean checkUserExists(String username) {
        logger.debug("Checking if user exists: {}", username);
        boolean exists = userRepository.existsByUsername(username);
        logger.debug("User {} exists: {}", username, exists);
        return exists;
    }
} 