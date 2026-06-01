package com.liquorlux.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResendOtpRequest {

    @NotBlank(message = "Session ID is required")
    private String sessionId;
}
