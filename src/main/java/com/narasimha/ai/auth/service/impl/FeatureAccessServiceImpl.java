package com.narasimha.ai.auth.service.impl;

import com.narasimha.ai.auth.entity.FeaturePermission;
import com.narasimha.ai.auth.entity.User;
import com.narasimha.ai.auth.repository.AgentVerificationRepository;
import com.narasimha.ai.auth.repository.UserSubscriptionRepository;
import com.narasimha.ai.auth.service.CurrentUserService;
import com.narasimha.ai.auth.service.FeatureAccessService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class FeatureAccessServiceImpl implements FeatureAccessService {

    private final CurrentUserService currentUserService;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final AgentVerificationRepository agentVerificationRepository;

    public FeatureAccessServiceImpl(
            CurrentUserService currentUserService,
            UserSubscriptionRepository userSubscriptionRepository,
            AgentVerificationRepository agentVerificationRepository) {
        this.currentUserService = currentUserService;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.agentVerificationRepository = agentVerificationRepository;
    }

    @Override
    public Mono<Boolean> hasPermission(FeaturePermission permission) {
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> hasPermission(user, permission))
                .onErrorReturn(false);
    }

    @Override
    public Mono<Boolean> hasPermission(User user, FeaturePermission permission) {
        if (user == null) {
            return Mono.just(false);
        }

        // ADMIN and SUPER_ADMIN roles bypass everything
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ADMIN") || r.getName().equals("SUPER_ADMIN"));
        if (isAdmin) {
            return Mono.just(true);
        }

        // Fetch user's active subscription plan
        return Mono.fromCallable(() -> userSubscriptionRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), "ACTIVE")
                        .map(us -> us.getSubscription().getPlan())
                        .orElse("FREE"))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(plan -> {
                    // Check RERA verification status if user claims to have AGENT role
                    boolean hasAgentRole = user.getRoles().stream().anyMatch(r -> r.getName().equals("AGENT"));
                    
                    Mono<Boolean> isAgentVerifiedMono;
                    if (hasAgentRole) {
                        isAgentVerifiedMono = Mono.fromCallable(() -> agentVerificationRepository.findByUserId(user.getId())
                                        .map(av -> "APPROVED".equals(av.getStatus()))
                                        .orElse(false))
                                .subscribeOn(Schedulers.boundedElastic());
                    } else {
                        isAgentVerifiedMono = Mono.just(false);
                    }

                    return isAgentVerifiedMono.map(isAgentVerified -> {
                        boolean hasInvestorRole = user.getRoles().stream().anyMatch(r -> r.getName().equals("INVESTOR")) || hasAgentRole;

                        switch (permission) {
                            case SEARCH:
                                return true;
                            case AI_CHAT:
                                return true;
                            case AI_ANALYTICS:
                            case ROI:
                            case WATCHLIST:
                            case PORTFOLIO:
                            case REPORTS:
                                // Requires INVESTOR or AGENT role, AND PRO subscription or higher
                                return hasInvestorRole && 
                                        (plan.equals("PRO") || plan.equals("AGENT") || plan.equals("ENTERPRISE"));
                            case PROPERTY_NUMBERS:
                            case COMPARABLES:
                            case LEADS:
                                // Requires AGENT role (verified) AND AGENT subscription or higher
                                return hasAgentRole && isAgentVerified && 
                                        (plan.equals("AGENT") || plan.equals("ENTERPRISE"));
                            case ADMIN_PANEL:
                                return false; // Handled by isAdmin check above
                            default:
                                return false;
                        }
                    });
                });
    }

    @Override
    public Mono<Boolean> canUseSearch() {
        return hasPermission(FeaturePermission.SEARCH);
    }

    @Override
    public Mono<Boolean> canUseAiChat() {
        return hasPermission(FeaturePermission.AI_CHAT);
    }

    @Override
    public Mono<Boolean> canUseAiAnalytics() {
        return hasPermission(FeaturePermission.AI_ANALYTICS);
    }

    @Override
    public Mono<Boolean> canViewPropertyNumbers() {
        return hasPermission(FeaturePermission.PROPERTY_NUMBERS);
    }

    @Override
    public Mono<Boolean> canUseRoi() {
        return hasPermission(FeaturePermission.ROI);
    }

    @Override
    public Mono<Boolean> canUseWatchlist() {
        return hasPermission(FeaturePermission.WATCHLIST);
    }

    @Override
    public Mono<Boolean> canUsePortfolio() {
        return hasPermission(FeaturePermission.PORTFOLIO);
    }

    @Override
    public Mono<Boolean> canGenerateReports() {
        return hasPermission(FeaturePermission.REPORTS);
    }

    @Override
    public Mono<Boolean> canUseComparables() {
        return hasPermission(FeaturePermission.COMPARABLES);
    }

    @Override
    public Mono<Boolean> canManageLeads() {
        return hasPermission(FeaturePermission.LEADS);
    }

    @Override
    public Mono<Boolean> canAccessAdminPanel() {
        return hasPermission(FeaturePermission.ADMIN_PANEL);
    }
}
