package com.narasimha.ai.auth.repository;

import com.narasimha.ai.auth.entity.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, UUID> {
    Optional<UserSubscription> findFirstByUserIdAndStatusOrderByEndDateDesc(UUID userId, String status);
    List<UserSubscription> findByUserId(UUID userId);
}
