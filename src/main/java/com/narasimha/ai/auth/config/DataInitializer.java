package com.narasimha.ai.auth.config;

import com.narasimha.ai.auth.entity.Role;
import com.narasimha.ai.auth.entity.Subscription;
import com.narasimha.ai.auth.repository.RoleRepository;
import com.narasimha.ai.auth.repository.SubscriptionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(RoleRepository roleRepository, 
                           SubscriptionRepository subscriptionRepository,
                           JdbcTemplate jdbcTemplate) {
        this.roleRepository = roleRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("ALTER TABLE refresh_tokens ALTER COLUMN token TYPE TEXT");
        } catch (Exception e) {
            // Table might not exist yet during hibernate generation, ignore
        }
        seedRoles();
        seedSubscriptions();
    }

    private void seedRoles() {
        List<String> rolesToSeed = List.of(
                "TENANT", "INVESTOR", "AGENT", "ADMIN", "AGENCY", 
                "DEVELOPER", "BANK", "RESEARCHER", "SUPER_ADMIN"
        );

        for (String roleName : rolesToSeed) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = Role.builder()
                        .name(roleName)
                        .description("Default description for " + roleName)
                        .active(true)
                        .build();
                roleRepository.save(role);
            }
        }
    }

    private void seedSubscriptions() {
        seedPlan("FREE", "Basic search and limited AI queries", BigDecimal.ZERO, BigDecimal.ZERO);
        seedPlan("PRO", "Premium search, yield calculations and analytics", new BigDecimal("49.00"), new BigDecimal("490.00"));
        seedPlan("AGENT", "Agent features and CRM utilities", new BigDecimal("99.00"), new BigDecimal("990.00"));
        seedPlan("ENTERPRISE", "Organization features and raw data API limits", new BigDecimal("299.00"), new BigDecimal("2990.00"));
    }

    private void seedPlan(String plan, String desc, BigDecimal monthlyPrice, BigDecimal annualPrice) {
        if (subscriptionRepository.findByPlan(plan).isEmpty()) {
            Subscription sub = Subscription.builder()
                    .plan(plan)
                    .description(desc)
                    .monthlyPrice(monthlyPrice)
                    .annualPrice(annualPrice)
                    .active(true)
                    .build();
            subscriptionRepository.save(sub);
        }
    }
}
