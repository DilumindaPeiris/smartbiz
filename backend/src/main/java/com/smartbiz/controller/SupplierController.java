package com.smartbiz.controller;

import com.smartbiz.dto.erp.SupplierRequest;
import com.smartbiz.entity.Supplier;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.SupplierRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.TenantHelper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD endpoints for Supplier management, scoped to the logged-in user's business.
 */
@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierRepository supplierRepository;
    private final TenantHelper tenantHelper;

    public SupplierController(SupplierRepository supplierRepository, TenantHelper tenantHelper) {
        this.supplierRepository = supplierRepository;
        this.tenantHelper = tenantHelper;
    }

    @GetMapping
    public List<Supplier> list(@AuthenticationPrincipal CustomUserDetails user) {
        Long businessId = tenantHelper.requireBusinessId(user);
        return supplierRepository.findByBusinessIdOrderByCreatedAtDesc(businessId);
    }

    @PostMapping
    public ResponseEntity<Supplier> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody SupplierRequest request
    ) {
        Supplier supplier = new Supplier();
        supplier.setBusiness(tenantHelper.requireBusiness(user));
        applyRequest(supplier, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierRepository.save(supplier));
    }

    @PutMapping("/{id}")
    public Supplier update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody SupplierRequest request
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Supplier supplier = supplierRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        applyRequest(supplier, request);
        return supplierRepository.save(supplier);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Supplier supplier = supplierRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        supplierRepository.delete(supplier);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(Supplier supplier, SupplierRequest request) {
        supplier.setName(request.getName().trim());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());
    }
}
