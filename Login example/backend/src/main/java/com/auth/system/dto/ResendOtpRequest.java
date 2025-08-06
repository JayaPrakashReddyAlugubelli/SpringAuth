package com.auth.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResendOtpRequest {
    
    @NotBlank(message = "Username is required")
    private String username;
} 