package com.narasimha.ai.auth.service;

import com.narasimha.ai.auth.entity.FeaturePermission;
import com.narasimha.ai.auth.entity.User;
import reactor.core.publisher.Mono;

public interface FeatureAccessService {
    Mono<Boolean> hasPermission(FeaturePermission permission);
    Mono<Boolean> hasPermission(User user, FeaturePermission permission);

    Mono<Boolean> canUseSearch();
    Mono<Boolean> canUseAiChat();
    Mono<Boolean> canUseAiAnalytics();
    Mono<Boolean> canViewPropertyNumbers();
    Mono<Boolean> canUseRoi();
    Mono<Boolean> canUseWatchlist();
    Mono<Boolean> canUsePortfolio();
    Mono<Boolean> canGenerateReports();
    Mono<Boolean> canUseComparables();
    Mono<Boolean> canManageLeads();
    Mono<Boolean> canAccessAdminPanel();
}
