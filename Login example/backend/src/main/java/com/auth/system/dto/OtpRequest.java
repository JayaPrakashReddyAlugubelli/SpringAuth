package com.auth.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpRequest {
    
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "OTP is required")
    private String otp;
} 