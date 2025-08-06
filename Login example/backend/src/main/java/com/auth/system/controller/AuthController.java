package com.auth.system.controller;

import com.auth.system.dto.*;
import com.auth.system.service.AuthService;
import com.auth.system.service.EmailService;
import com.auth.system.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    
    private static final Logger logger = LogManager.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private OtpService otpService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("Received registration request for username: {}", request.getUsername());
        try {
            authService.register(request);
            logger.info("Registration successful for username: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success("User registered successfully"));
        } catch (Exception e) {
            logger.error("Registration failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Received login request for username: {}", request.getUsername());
        try {
            authService.login(request);
            logger.info("Login successful for username: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success("OTP sent to your email"));
        } catch (Exception e) {
            logger.error("Login failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<JwtResponse>> verifyOtp(@Valid @RequestBody OtpRequest request) {
        logger.info("Received OTP verification request for username: {}", request.getUsername());
        try {
            JwtResponse jwtResponse = authService.verifyOtp(request.getUsername(), request.getOtp());
            logger.info("OTP verification successful for username: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success("Login successful", jwtResponse));
        } catch (Exception e) {
            logger.error("OTP verification failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<String>> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        logger.info("Received OTP resend request for username: {}", request.getUsername());
        try {
            authService.resendOtp(request.getUsername());
            logger.info("OTP resend successful for username: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success("New OTP sent to your email"));
        } catch (Exception e) {
            logger.error("OTP resend failed for username {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // Debug endpoint to check if user exists (remove in production)
    @GetMapping("/debug/user/{username}")
    public ResponseEntity<ApiResponse<Object>> checkUserExists(@PathVariable String username) {
        logger.info("Debug: Checking if user exists: {}", username);
        try {
            boolean exists = authService.checkUserExists(username);
            if (exists) {
                return ResponseEntity.ok(ApiResponse.success("User exists", Map.of("exists", true, "username", username)));
            } else {
                return ResponseEntity.ok(ApiResponse.success("User does not exist", Map.of("exists", false, "username", username)));
            }
        } catch (Exception e) {
            logger.error("Debug: Error checking user existence: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // Debug endpoint to test email configuration (remove in production)
    @GetMapping("/debug/email/test")
    public ResponseEntity<ApiResponse<Object>> testEmailConfiguration() {
        logger.info("Debug: Testing email configuration");
        try {
            // Test email service by sending a test OTP
            emailService.sendOtpEmail("test@example.com", "123456");
            return ResponseEntity.ok(ApiResponse.success("Email configuration test successful", 
                Map.of("status", "working", "message", "Email service is working (OTP logged to console)")));
        } catch (Exception e) {
            logger.error("Debug: Email configuration test failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error("Email configuration test failed: " + e.getMessage()));
        }
    }

    // Debug endpoint to test multiple users OTP generation (remove in production)
    @GetMapping("/debug/otp/multiple-users")
    public ResponseEntity<ApiResponse<Object>> testMultipleUsersOtp() {
        logger.info("Debug: Testing multiple users OTP generation");
        try {
            // Generate OTP for user "otter"
            LoginRequest otterRequest = new LoginRequest();
            otterRequest.setUsername("otter");
            otterRequest.setPassword("password");
            authService.login(otterRequest);
            
            // Generate OTP for user "ittechie" 
            LoginRequest ittechieRequest = new LoginRequest();
            ittechieRequest.setUsername("ittechie");
            ittechieRequest.setPassword("password");
            authService.login(ittechieRequest);
            
            return ResponseEntity.ok(ApiResponse.success("Multiple users OTP test successful", 
                Map.of("status", "working", "message", "Check logs for OTPs for both users")));
        } catch (Exception e) {
            logger.error("Debug: Multiple users OTP test failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error("Multiple users OTP test failed: " + e.getMessage()));
        }
    }

    // Debug endpoint to check all OTPs in database (remove in production)
    @GetMapping("/debug/otp/all")
    public ResponseEntity<ApiResponse<Object>> getAllOtps() {
        logger.info("Debug: Checking all OTPs in database");
        try {
            otpService.logAllOtps();
            return ResponseEntity.ok(ApiResponse.success("All OTPs retrieved", 
                Map.of("message", "Check backend logs for all OTPs in database")));
        } catch (Exception e) {
            logger.error("Debug: Failed to get all OTPs: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get all OTPs: " + e.getMessage()));
        }
    }

    // Check username availability for real-time validation
    @GetMapping("/check-username/{username}")
    public ResponseEntity<ApiResponse<Object>> checkUsernameAvailability(@PathVariable String username) {
        logger.info("Checking username availability for: {}", username);
        try {
            boolean isAvailable = !authService.checkUserExists(username);
            Map<String, Object> data = Map.of(
                "username", username,
                "available", isAvailable,
                "message", isAvailable ? "Username is available" : "Username already exists"
            );
            return ResponseEntity.ok(ApiResponse.success("Username availability checked", data));
        } catch (Exception e) {
            logger.error("Error checking username availability: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error("Error checking username availability"));
        }
    }
} 