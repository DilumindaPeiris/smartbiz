package com.smartbiz.controller;

import com.smartbiz.dto.erp.SaleRequest;
import com.smartbiz.entity.Invoice;
import com.smartbiz.entity.Sale;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Sales & Invoice REST endpoints.
 */
@RestController
@RequestMapping("/api")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping("/sales")
    public List<Sale> listSales(@AuthenticationPrincipal CustomUserDetails user) {
        return saleService.listSales(user);
    }

    @PostMapping("/sales")
    public ResponseEntity<Invoice> createSale(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody SaleRequest request
    ) {
        Invoice invoice = saleService.createSale(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    @GetMapping("/invoices")
    public List<Invoice> listInvoices(@AuthenticationPrincipal CustomUserDetails user) {
        return saleService.listInvoices(user);
    }

    @GetMapping("/invoices/{id}")
    public Invoice getInvoice(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        return saleService.getInvoice(user, id);
    }

    @PatchMapping("/invoices/{id}/status")
    public Invoice updateInvoiceStatus(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        return saleService.updateInvoiceStatus(user, id, body.get("status"));
    }
}
