package com.smartbiz.config;

import com.smartbiz.entity.Role;
import com.smartbiz.entity.SubscriptionPlan;
import com.smartbiz.entity.User;
import com.smartbiz.repository.SubscriptionPlanRepository;
import com.smartbiz.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds default Subscription Plans and a default System Admin account on first startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SubscriptionPlanRepository planRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            SubscriptionPlanRepository planRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedPlans();
        seedAdmin();
    }

    private void seedPlans() {
        if (planRepository.count() == 0) {
            planRepository.save(new SubscriptionPlan(
                    "FREE", BigDecimal.ZERO, 30, "Starter plan for small shops (30 AI requests/month)"));
            planRepository.save(new SubscriptionPlan(
                    "PRO", new BigDecimal("29.00"), 500, "Growing SMEs with advanced AI reports (500 AI requests/month)"));
            planRepository.save(new SubscriptionPlan(
                    "ENTERPRISE", new BigDecimal("99.00"), 5000, "Unlimited team growth & priority AI insights"));
        }
    }

    private void seedAdmin() {
        if (!userRepository.existsByRole(Role.ADMIN)) {
            User admin = new User();
            admin.setFullName("SmartBiz Admin");
            admin.setEmail("admin@smartbiz.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }
    }
}
