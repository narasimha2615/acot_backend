package com.narasimha.ai.auth.controller;

import com.narasimha.ai.auth.dto.*;
import com.narasimha.ai.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Mono<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request)
                .map(profile -> ApiResponse.success(profile, "User registered successfully"));
    }

    @PostMapping("/login")
    public Mono<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .map(loginResponse -> ApiResponse.success(loginResponse, "Login successful"));
    }

    @PostMapping("/refresh")
    public Mono<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request)
                .map(loginResponse -> ApiResponse.success(loginResponse, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public Mono<ApiResponse<Void>> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        return authService.logout(authHeader)
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Logged out successfully")));
    }

    @GetMapping("/me")
    public Mono<ApiResponse<UserProfileResponse>> getProfile() {
        return authService.getProfile()
                .map(profile -> ApiResponse.success(profile, "User profile retrieved successfully"));
    }

    @PutMapping("/profile")
    public Mono<ApiResponse<UserProfileResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(request)
                .map(profile -> ApiResponse.success(profile, "User profile updated successfully"));
    }

    @PutMapping("/change-password")
    public Mono<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        return authService.changePassword(request)
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Password changed successfully")));
    }
}
