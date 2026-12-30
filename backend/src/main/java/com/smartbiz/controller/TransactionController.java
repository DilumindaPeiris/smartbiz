package com.smartbiz.controller;

import com.smartbiz.dto.erp.TransactionRequest;
import com.smartbiz.entity.Transaction;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.TransactionRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.TenantHelper;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Daily income & expense tracking endpoints.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final TenantHelper tenantHelper;

    public TransactionController(TransactionRepository transactionRepository, TenantHelper tenantHelper) {
        this.transactionRepository = transactionRepository;
        this.tenantHelper = tenantHelper;
    }

    @GetMapping
    public List<Transaction> list(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String type
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        List<Transaction> results = (from != null && to != null)
                ? transactionRepository.findByBusinessIdAndTransactionDateBetweenOrderByTransactionDateDesc(businessId, from, to)
                : transactionRepository.findByBusinessIdOrderByTransactionDateDescCreatedAtDesc(businessId);

        if (type != null && !type.isBlank()) {
            return results.stream()
                    .filter(t -> t.getType().equalsIgnoreCase(type))
                    .toList();
        }
        return results;
    }

    @PostMapping
    public ResponseEntity<Transaction> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody TransactionRequest request
    ) {
        Transaction tx = new Transaction();
        tx.setBusiness(tenantHelper.requireBusiness(user));
        applyRequest(tx, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionRepository.save(tx));
    }

    @PutMapping("/{id}")
    public Transaction update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Transaction tx = transactionRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        applyRequest(tx, request);
        return transactionRepository.save(tx);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Transaction tx = transactionRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        transactionRepository.delete(tx);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(Transaction tx, TransactionRequest request) {
        String normalizedType = request.getType().trim().toUpperCase();
        if (!normalizedType.equals("INCOME") && !normalizedType.equals("EXPENSE")) {
            throw new IllegalArgumentException("Transaction type must be INCOME or EXPENSE");
        }
        tx.setType(normalizedType);
        tx.setCategory(request.getCategory().trim());
        tx.setAmount(request.getAmount());
        tx.setTransactionDate(request.getTransactionDate() != null ? request.getTransactionDate() : LocalDate.now());
        tx.setDescription(request.getDescription());
    }
}
