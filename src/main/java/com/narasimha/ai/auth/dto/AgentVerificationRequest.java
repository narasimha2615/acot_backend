package com.narasimha.ai.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgentVerificationRequest {

    @NotBlank(message = "RERA registration number is required")
    private String reraNumber;

    @NotBlank(message = "License document URI or content is required")
    private String licenseDocument;
}
