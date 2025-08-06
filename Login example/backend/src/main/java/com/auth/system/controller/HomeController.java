package com.auth.system.controller;

import com.auth.system.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
@CrossOrigin(origins = "http://localhost:3000")
public class HomeController {

    @GetMapping("/welcome")
    public ResponseEntity<ApiResponse<Map<String, Object>>> welcome() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        Map<String, Object> data = new HashMap<>();
        data.put("message", "Welcome to the application!");
        data.put("username", username);
        data.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(ApiResponse.success("Welcome message", data));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("username", username);
        profile.put("role", "USER");
        profile.put("lastLogin", System.currentTimeMillis());
        
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
    }
} 