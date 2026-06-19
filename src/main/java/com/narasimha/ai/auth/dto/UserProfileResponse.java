package com.narasimha.ai.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String status;
    private UUID organizationId;
    private String profileImage;
    private boolean emailVerified;
    private LocalDateTime lastLogin;
    private Set<String> roles;
    private String subscriptionPlan;
}
