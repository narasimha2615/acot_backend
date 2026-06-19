package com.narasimha.ai.auth.service.impl;

import com.narasimha.ai.auth.dto.*;
import com.narasimha.ai.auth.entity.*;
import com.narasimha.ai.auth.repository.*;
import com.narasimha.ai.auth.security.JwtProvider;
import com.narasimha.ai.auth.service.AuthService;
import com.narasimha.ai.auth.service.CurrentUserService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final CurrentUserService currentUserService;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            SubscriptionRepository subscriptionRepository,
            UserSubscriptionRepository userSubscriptionRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public Mono<UserProfileResponse> register(RegisterRequest request) {
        return Mono.fromCallable(() -> {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email is already registered");
            }
            if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
                throw new IllegalArgumentException("Phone number is already registered");
            }

            Role tenantRole = roleRepository.findByName("TENANT")
                    .orElseThrow(() -> new IllegalStateException("Default role TENANT not found. Seeding error."));

            User user = User.builder()
                    .id(UUID.randomUUID())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .status(UserStatus.ACTIVE)
                    .roles(Collections.singleton(tenantRole))
                    .emailVerified(false)
                    .createdBy("SELF_REGISTRATION")
                    .updatedBy("SELF_REGISTRATION")
                    .build();

            User savedUser = userRepository.save(user);

            Subscription freeSub = subscriptionRepository.findByPlan("FREE")
                    .orElseThrow(() -> new IllegalStateException("Default subscription FREE not found. Seeding error."));

            UserSubscription userSub = UserSubscription.builder()
                    .id(UUID.randomUUID())
                    .user(savedUser)
                    .subscription(freeSub)
                    .status("ACTIVE")
                    .startDate(LocalDateTime.now())
                    .endDate(LocalDateTime.now().plusYears(100))
                    .autoRenew(true)
                    .build();

            userSubscriptionRepository.save(userSub);

            return mapToProfileResponse(savedUser, "FREE");
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<LoginResponse> login(LoginRequest request) {
        return Mono.fromCallable(() -> {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid email or password");
            }

            if (user.getStatus() == UserStatus.LOCKED) {
                throw new IllegalStateException("Your account is locked. Please contact support.");
            }
            if (user.getStatus() == UserStatus.INACTIVE) {
                throw new IllegalStateException("Your account is inactive.");
            }

            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            String activePlan = userSubscriptionRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), "ACTIVE")
                    .map(us -> us.getSubscription().getPlan())
                    .orElse("FREE");

            String accessToken = jwtProvider.generateAccessToken(user, activePlan);
            String refreshTokenString = jwtProvider.generateRefreshToken(user);

            RefreshToken refreshToken = RefreshToken.builder()
                    .id(UUID.randomUUID())
                    .user(user)
                    .token(refreshTokenString)
                    .expiryDate(LocalDateTime.now().plusDays(7))
                    .revoked(false)
                    .build();

            refreshTokenRepository.save(refreshToken);

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshTokenString)
                    .tokenType("Bearer")
                    .expiresIn(3600) // 1 hour
                    .build();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<LoginResponse> refresh(RefreshRequest request) {
        return Mono.fromCallable(() -> {
            String refreshTokenString = request.getRefreshToken();
            if (!jwtProvider.validateToken(refreshTokenString)) {
                throw new BadCredentialsException("Invalid refresh token");
            }

            RefreshToken dbToken = refreshTokenRepository.findByToken(refreshTokenString)
                    .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

            if (dbToken.isRevoked() || dbToken.getExpiryDate().isBefore(LocalDateTime.now())) {
                throw new BadCredentialsException("Refresh token is expired or revoked");
            }

            User user = userRepository.findById(dbToken.getUser().getId())
                    .orElseThrow(() -> new BadCredentialsException("User not found"));
            if (user.getStatus() == UserStatus.LOCKED || user.getStatus() == UserStatus.INACTIVE) {
                throw new IllegalStateException("User account is locked or inactive");
            }

            String activePlan = userSubscriptionRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), "ACTIVE")
                    .map(us -> us.getSubscription().getPlan())
                    .orElse("FREE");

            String newAccessToken = jwtProvider.generateAccessToken(user, activePlan);
            String newRefreshTokenString = jwtProvider.generateRefreshToken(user);

            // Rotate refresh token
            refreshTokenRepository.delete(dbToken);

            RefreshToken newDbToken = RefreshToken.builder()
                    .id(UUID.randomUUID())
                    .user(user)
                    .token(newRefreshTokenString)
                    .expiryDate(LocalDateTime.now().plusDays(7))
                    .revoked(false)
                    .build();

            refreshTokenRepository.save(newDbToken);

            return LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshTokenString)
                    .tokenType("Bearer")
                    .expiresIn(3600)
                    .build();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<Void> logout(String authHeader) {
        return Mono.fromRunnable(() -> {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String accessToken = authHeader.substring(7);
                if (jwtProvider.validateToken(accessToken)) {
                    String userIdStr = jwtProvider.getClaims(accessToken).get("userId", String.class);
                    if (userIdStr != null) {
                        UUID userId = UUID.fromString(userIdStr);
                        // Revoke all refresh tokens for user (logs out of all devices)
                        refreshTokenRepository.deleteByUserId(userId);
                    }
                }
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<UserProfileResponse> getProfile() {
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> Mono.fromCallable(() -> {
                    String activePlan = userSubscriptionRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), "ACTIVE")
                            .map(us -> us.getSubscription().getPlan())
                            .orElse("FREE");
                    return mapToProfileResponse(user, activePlan);
                }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    @Transactional
    public Mono<UserProfileResponse> updateProfile(UpdateProfileRequest request) {
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> Mono.fromCallable(() -> {
                    user.setFirstName(request.getFirstName());
                    user.setLastName(request.getLastName());
                    user.setPhone(request.getPhone());
                    if (request.getProfileImage() != null) {
                        user.setProfileImage(request.getProfileImage());
                    }
                    user.setUpdatedBy(user.getEmail());
                    User savedUser = userRepository.save(user);

                    String activePlan = userSubscriptionRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(savedUser.getId(), "ACTIVE")
                            .map(us -> us.getSubscription().getPlan())
                            .orElse("FREE");
                    return mapToProfileResponse(savedUser, activePlan);
                }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    @Transactional
    public Mono<Void> changePassword(ChangePasswordRequest request) {
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> Mono.fromRunnable(() -> {
                    if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                        throw new IllegalArgumentException("Incorrect old password");
                    }
                    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                    userRepository.save(user);
                }).subscribeOn(Schedulers.boundedElastic()).then());
    }

    private UserProfileResponse mapToProfileResponse(User user, String subscriptionPlan) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus().name())
                .organizationId(user.getOrganization() != null ? user.getOrganization().getId() : null)
                .profileImage(user.getProfileImage())
                .emailVerified(user.isEmailVerified())
                .lastLogin(user.getLastLogin())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .subscriptionPlan(subscriptionPlan)
                .build();
    }
}
