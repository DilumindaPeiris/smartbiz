package com.smartbiz.controller;

import com.smartbiz.dto.erp.CustomerRequest;
import com.smartbiz.entity.Customer;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.CustomerRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.TenantHelper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD endpoints for Customer management, scoped to the logged-in user's business.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final TenantHelper tenantHelper;

    public CustomerController(CustomerRepository customerRepository, TenantHelper tenantHelper) {
        this.customerRepository = customerRepository;
        this.tenantHelper = tenantHelper;
    }

    @GetMapping
    public List<Customer> list(@AuthenticationPrincipal CustomUserDetails user) {
        Long businessId = tenantHelper.requireBusinessId(user);
        return customerRepository.findByBusinessIdOrderByCreatedAtDesc(businessId);
    }

    @PostMapping
    public ResponseEntity<Customer> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CustomerRequest request
    ) {
        Customer customer = new Customer();
        customer.setBusiness(tenantHelper.requireBusiness(user));
        applyRequest(customer, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerRepository.save(customer));
    }

    @PutMapping("/{id}")
    public Customer update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Customer customer = customerRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        applyRequest(customer, request);
        return customerRepository.save(customer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Customer customer = customerRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customerRepository.delete(customer);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(Customer customer, CustomerRequest request) {
        customer.setName(request.getName().trim());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setNotes(request.getNotes());
    }
}
