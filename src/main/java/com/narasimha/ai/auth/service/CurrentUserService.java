package com.narasimha.ai.auth.service;

import com.narasimha.ai.auth.entity.User;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.UUID;

public interface CurrentUserService {
    Mono<UUID> getCurrentUserId();
    Mono<String> getCurrentUserEmail();
    Mono<Set<String>> getCurrentUserRoles();
    Mono<String> getCurrentUserSubscriptionPlan();
    Mono<UUID> getCurrentUserOrganizationId();
    Mono<User> getCurrentUserEntity();
}
