package com.narasimha.ai.auth.service;

import com.narasimha.ai.auth.dto.*;
import reactor.core.publisher.Mono;

public interface AuthService {
    Mono<UserProfileResponse> register(RegisterRequest request);
    Mono<LoginResponse> login(LoginRequest request);
    Mono<LoginResponse> refresh(RefreshRequest request);
    Mono<Void> logout(String authHeader);
    Mono<UserProfileResponse> getProfile();
    Mono<UserProfileResponse> updateProfile(UpdateProfileRequest request);
    Mono<Void> changePassword(ChangePasswordRequest request);
}
