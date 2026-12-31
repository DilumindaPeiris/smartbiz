package com.smartbiz.controller;

import com.smartbiz.dto.admin.SubscriptionPlanRequest;
import com.smartbiz.entity.AiUsageLog;
import com.smartbiz.entity.Business;
import com.smartbiz.entity.SubscriptionPlan;
import com.smartbiz.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Web-Only Admin Panel REST endpoints.
 * Protected at BOTH URL level (SecurityConfig) and Method level (@PreAuthorize).
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // --- System-Wide Statistics ---

    @GetMapping("/stats")
    public Map<String, Object> getSystemStats() {
        return adminService.getSystemStats();
    }

    // --- Manage Registered Businesses ---

    @GetMapping("/businesses")
    public List<Business> listBusinesses() {
        return adminService.listBusinesses();
    }

    @PatchMapping("/businesses/{id}/status")
    public Business updateBusinessStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return adminService.updateBusinessStatus(id, body.get("status"));
    }

    @PatchMapping("/businesses/{id}/plan")
    public Business updateBusinessPlan(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body
    ) {
        Long planId = body.get("planId");
        if (planId == null) {
            throw new IllegalArgumentException("planId is required");
        }
        return adminService.updateBusinessPlan(id, planId);
    }

    // --- Review AI Usage Logs ---

    @GetMapping("/ai-logs")
    public List<AiUsageLog> listAiUsageLogs() {
        return adminService.listAiUsageLogs();
    }

    // --- Manage Pricing / Subscription Plans ---

    @GetMapping("/plans")
    public List<SubscriptionPlan> listPlans() {
        return adminService.listPlans();
    }

    @PostMapping("/plans")
    public ResponseEntity<SubscriptionPlan> createPlan(@Valid @RequestBody SubscriptionPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createPlan(request));
    }

    @PutMapping("/plans/{id}")
    public SubscriptionPlan updatePlan(
            @PathVariable Long id,
            @Valid @RequestBody SubscriptionPlanRequest request
    ) {
        return adminService.updatePlan(id, request);
    }

    @DeleteMapping("/plans/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        adminService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }
}
