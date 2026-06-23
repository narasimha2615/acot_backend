package com.auth.controller;

import com.auth.dto.*;
import com.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Mono<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return Mono.fromCallable(() -> authService.register(request))
                .subscribeOn(Schedulers.boundedElastic())
                .map(profile -> ApiResponse.success(profile, "User registered successfully"));
    }

    @PostMapping("/login")
    public Mono<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return Mono.fromCallable(() -> authService.login(request))
                .subscribeOn(Schedulers.boundedElastic())
                .map(loginResponse -> ApiResponse.success(loginResponse, "Login successful"));
    }

    @PostMapping("/refresh")
    public Mono<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return Mono.fromCallable(() -> authService.refresh(request))
                .subscribeOn(Schedulers.boundedElastic())
                .map(loginResponse -> ApiResponse.success(loginResponse, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public Mono<ApiResponse<Void>> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        return Mono.fromRunnable(() -> authService.logout(authHeader))
                .subscribeOn(Schedulers.boundedElastic())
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
