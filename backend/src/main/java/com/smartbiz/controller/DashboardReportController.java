package com.smartbiz.controller;

import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.ReportService;
import com.smartbiz.service.TenantHelper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/**
 * Dashboard KPIs and Sales Report endpoints for Web & Mobile.
 */
@RestController
@RequestMapping("/api")
public class DashboardReportController {

    private final ReportService reportService;
    private final TenantHelper tenantHelper;

    public DashboardReportController(ReportService reportService, TenantHelper tenantHelper) {
        this.reportService = reportService;
        this.tenantHelper = tenantHelper;
    }

    @GetMapping("/dashboard/summary")
    public Map<String, Object> dashboardSummary(@AuthenticationPrincipal CustomUserDetails user) {
        return reportService.getDashboardSummary(tenantHelper.requireBusinessId(user));
    }

    @GetMapping("/reports/sales")
    public Map<String, Object> salesReport(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return reportService.getSalesReport(tenantHelper.requireBusinessId(user), from, to);
    }
}
