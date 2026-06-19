package com.narasimha.ai.auth.service.impl;

import com.narasimha.ai.auth.entity.User;
import com.narasimha.ai.auth.repository.UserRepository;
import com.narasimha.ai.auth.security.UserPrincipal;
import com.narasimha.ai.auth.service.CurrentUserService;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Set;
import java.util.UUID;

@Service
public class CurrentUserServiceImpl implements CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private Mono<UserPrincipal> getPrincipal() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(auth -> auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserPrincipal)
                .map(auth -> (UserPrincipal) auth.getPrincipal());
    }

    @Override
    public Mono<UUID> getCurrentUserId() {
        return getPrincipal().map(UserPrincipal::getId);
    }

    @Override
    public Mono<String> getCurrentUserEmail() {
        return getPrincipal().map(UserPrincipal::getEmail);
    }

    @Override
    public Mono<Set<String>> getCurrentUserRoles() {
        return getPrincipal().map(UserPrincipal::getRoles);
    }

    @Override
    public Mono<String> getCurrentUserSubscriptionPlan() {
        return getPrincipal().map(UserPrincipal::getSubscription);
    }

    @Override
    public Mono<UUID> getCurrentUserOrganizationId() {
        return getPrincipal().map(UserPrincipal::getOrganizationId);
    }

    @Override
    public Mono<User> getCurrentUserEntity() {
        return getCurrentUserId()
                .flatMap(userId -> Mono.fromCallable(() -> userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found: " + userId)))
                        .subscribeOn(Schedulers.boundedElastic()));
    }
}
