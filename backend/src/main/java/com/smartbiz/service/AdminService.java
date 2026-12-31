package com.smartbiz.service;

import com.smartbiz.dto.admin.SubscriptionPlanRequest;
import com.smartbiz.entity.AiUsageLog;
import com.smartbiz.entity.Business;
import com.smartbiz.entity.SubscriptionPlan;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for the Web-Only System Admin Panel:
 * - Manage registered businesses (activate/suspend, change plan)
 * - Review AI usage logs
 * - View system-wide platform statistics
 * - Manage pricing & subscription plans
 */
@Service
public class AdminService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final SubscriptionPlanRepository planRepository;
    private final AiUsageLogRepository aiUsageLogRepository;

    public AdminService(
            BusinessRepository businessRepository,
            UserRepository userRepository,
            SaleRepository saleRepository,
            ProductRepository productRepository,
            SubscriptionPlanRepository planRepository,
            AiUsageLogRepository aiUsageLogRepository
    ) {
        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.aiUsageLogRepository = aiUsageLogRepository;
    }

    // --- 1. Manage Registered Businesses ---

    public List<Business> listBusinesses() {
        return businessRepository.findAll();
    }

    @Transactional
    public Business updateBusinessStatus(Long businessId, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!normalized.equals("ACTIVE") && !normalized.equals("SUSPENDED")) {
            throw new IllegalArgumentException("Status must be ACTIVE or SUSPENDED");
        }
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        business.setStatus(normalized);
        return businessRepository.save(business);
    }

    @Transactional
    public Business updateBusinessPlan(Long businessId, Long planId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));
        business.setSubscriptionPlan(plan);
        return businessRepository.save(business);
    }

    // --- 2. Review AI Usage Logs ---

    public List<AiUsageLog> listAiUsageLogs() {
        return aiUsageLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    // --- 3. System-Wide Statistics ---

    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBusinesses", businessRepository.count());
        stats.put("activeBusinesses", businessRepository.countByStatus("ACTIVE"));
        stats.put("suspendedBusinesses", businessRepository.countByStatus("SUSPENDED"));
        stats.put("totalUsers", userRepository.count());
        stats.put("totalProducts", productRepository.count());
        stats.put("totalSalesCount", saleRepository.count());
        BigDecimal totalPlatformRevenue = saleRepository.sumAllTotalAmount();
        stats.put("totalPlatformRevenue", totalPlatformRevenue != null ? totalPlatformRevenue : BigDecimal.ZERO);
        stats.put("totalAiRequests", aiUsageLogRepository.count());
        stats.put("totalAiTokensUsed", aiUsageLogRepository.sumTotalTokensUsed());
        stats.put("totalSubscriptionPlans", planRepository.count());
        return stats;
    }

    // --- 4. Manage Pricing & Subscription Plans ---

    public List<SubscriptionPlan> listPlans() {
        return planRepository.findAll();
    }

    @Transactional
    public SubscriptionPlan createPlan(SubscriptionPlanRequest request) {
        String normalizedName = request.getName().trim().toUpperCase();
        if (planRepository.findByName(normalizedName).isPresent()) {
            throw new IllegalArgumentException("A subscription plan with name '" + normalizedName + "' already exists");
        }
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setName(normalizedName);
        plan.setMonthlyPrice(request.getMonthlyPrice());
        plan.setAiMonthlyLimit(request.getAiMonthlyLimit());
        plan.setDescription(request.getDescription());
        plan.setActive(request.getActive() != null ? request.getActive() : true);
        return planRepository.save(plan);
    }

    @Transactional
    public SubscriptionPlan updatePlan(Long planId, SubscriptionPlanRequest request) {
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));
        plan.setName(request.getName().trim().toUpperCase());
        plan.setMonthlyPrice(request.getMonthlyPrice());
        plan.setAiMonthlyLimit(request.getAiMonthlyLimit());
        plan.setDescription(request.getDescription());
        if (request.getActive() != null) {
            plan.setActive(request.getActive());
        }
        return planRepository.save(plan);
    }

    @Transactional
    public void deletePlan(Long planId) {
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));
        planRepository.delete(plan);
    }
}
