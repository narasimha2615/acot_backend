package com.auth.service;

import com.auth.dto.*;
import reactor.core.publisher.Mono;

public interface AuthService {
    UserProfileResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(RefreshRequest request);
    void logout(String authHeader);
    Mono<UserProfileResponse> getProfile();
    Mono<UserProfileResponse> updateProfile(UpdateProfileRequest request);
    Mono<Void> changePassword(ChangePasswordRequest request);
}
