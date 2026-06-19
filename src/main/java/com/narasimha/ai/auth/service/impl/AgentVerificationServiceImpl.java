package com.narasimha.ai.auth.service.impl;

import com.narasimha.ai.auth.dto.AgentVerificationRequest;
import com.narasimha.ai.auth.entity.*;
import com.narasimha.ai.auth.repository.*;
import com.narasimha.ai.auth.service.AgentVerificationService;
import com.narasimha.ai.auth.service.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AgentVerificationServiceImpl implements AgentVerificationService {

    private final AgentVerificationRepository agentVerificationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final CurrentUserService currentUserService;

    public AgentVerificationServiceImpl(
            AgentVerificationRepository agentVerificationRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            SubscriptionRepository subscriptionRepository,
            UserSubscriptionRepository userSubscriptionRepository,
            CurrentUserService currentUserService) {
        this.agentVerificationRepository = agentVerificationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional
    public Mono<Void> submitVerification(AgentVerificationRequest request) {
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> Mono.fromRunnable(() -> {
                    agentVerificationRepository.findByUserId(user.getId())
                            .ifPresent(av -> {
                                if ("APPROVED".equals(av.getStatus())) {
                                    throw new IllegalStateException("You are already a verified Agent");
                                } else if ("PENDING".equals(av.getStatus())) {
                                    throw new IllegalStateException("You have a pending verification request");
                                }
                            });

                    // Check if RERA number is unique across active agents
                    agentVerificationRepository.findByReraNumber(request.getReraNumber())
                            .ifPresent(av -> {
                                if ("APPROVED".equals(av.getStatus())) {
                                    throw new IllegalArgumentException("RERA number is already registered by another verified Agent");
                                }
                            });

                    AgentVerification verification = AgentVerification.builder()
                            .id(UUID.randomUUID())
                            .user(user)
                            .reraNumber(request.getReraNumber())
                            .licenseDocument(request.getLicenseDocument())
                            .status("PENDING")
                            .submittedAt(LocalDateTime.now())
                            .build();

                    agentVerificationRepository.save(verification);
                }).subscribeOn(Schedulers.boundedElastic()).then());
    }

    @Override
    @Transactional
    public Mono<Void> approveVerification(UUID verificationId, String adminUserEmail) {
        return Mono.fromRunnable(() -> {
            AgentVerification verification = agentVerificationRepository.findById(verificationId)
                    .orElseThrow(() -> new IllegalArgumentException("Verification request not found"));

            if (!"PENDING".equals(verification.getStatus())) {
                throw new IllegalStateException("Verification request is already processed: " + verification.getStatus());
            }

            verification.setStatus("APPROVED");
            verification.setVerifiedAt(LocalDateTime.now());
            verification.setVerifiedBy(adminUserEmail);
            agentVerificationRepository.save(verification);

            User user = verification.getUser();
            Role agentRole = roleRepository.findByName("AGENT")
                    .orElseThrow(() -> new IllegalStateException("Role AGENT not found. Seeding error."));

            user.getRoles().add(agentRole);
            user.setUpdatedBy(adminUserEmail);
            userRepository.save(user);

            // Fetch AGENT subscription plan
            Subscription agentSub = subscriptionRepository.findByPlan("AGENT")
                    .orElseThrow(() -> new IllegalStateException("Plan AGENT not found. Seeding error."));

            // Cancel any current active subscription
            List<UserSubscription> activeSubs = userSubscriptionRepository.findByUserId(user.getId());
            for (UserSubscription activeSub : activeSubs) {
                if ("ACTIVE".equals(activeSub.getStatus())) {
                    activeSub.setStatus("CANCELLED");
                    userSubscriptionRepository.save(activeSub);
                }
            }

            // Assign new AGENT subscription
            UserSubscription userSub = UserSubscription.builder()
                    .id(UUID.randomUUID())
                    .user(user)
                    .subscription(agentSub)
                    .status("ACTIVE")
                    .startDate(LocalDateTime.now())
                    .endDate(LocalDateTime.now().plusYears(1)) // 1 year agent sub
                    .autoRenew(true)
                    .build();

            userSubscriptionRepository.save(userSub);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    @Transactional
    public Mono<Void> rejectVerification(UUID verificationId, String adminUserEmail) {
        return Mono.fromRunnable(() -> {
            AgentVerification verification = agentVerificationRepository.findById(verificationId)
                    .orElseThrow(() -> new IllegalArgumentException("Verification request not found"));

            if (!"PENDING".equals(verification.getStatus())) {
                throw new IllegalStateException("Verification request is already processed: " + verification.getStatus());
            }

            verification.setStatus("REJECTED");
            verification.setVerifiedAt(LocalDateTime.now());
            verification.setVerifiedBy(adminUserEmail);
            agentVerificationRepository.save(verification);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
