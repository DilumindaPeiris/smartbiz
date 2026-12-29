package com.smartbiz.controller;

import com.smartbiz.dto.erp.ProductRequest;
import com.smartbiz.entity.Product;
import com.smartbiz.entity.Supplier;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.ProductRepository;
import com.smartbiz.repository.SupplierRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.service.TenantHelper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Product and stock management endpoints (add, update, delete, low-stock alerts, quick stock adjustment).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final TenantHelper tenantHelper;

    public ProductController(
            ProductRepository productRepository,
            SupplierRepository supplierRepository,
            TenantHelper tenantHelper
    ) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.tenantHelper = tenantHelper;
    }

    @GetMapping
    public List<Product> list(@AuthenticationPrincipal CustomUserDetails user) {
        Long businessId = tenantHelper.requireBusinessId(user);
        return productRepository.findByBusinessIdOrderByNameAsc(businessId);
    }

    @GetMapping("/low-stock")
    public List<Product> lowStock(@AuthenticationPrincipal CustomUserDetails user) {
        Long businessId = tenantHelper.requireBusinessId(user);
        return productRepository.findLowStockProducts(businessId);
    }

    @PostMapping
    public ResponseEntity<Product> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody ProductRequest request
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Product product = new Product();
        product.setBusiness(tenantHelper.requireBusiness(user));
        applyRequest(product, request, businessId);
        return ResponseEntity.status(HttpStatus.CREATED).body(productRepository.save(product));
    }

    @PutMapping("/{id}")
    public Product update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Product product = productRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        applyRequest(product, request, businessId);
        return productRepository.save(product);
    }

    /**
     * Quick stock update (e.g., from Mobile App: { "stockQuantity": 25 }).
     */
    @PatchMapping("/{id}/stock")
    public Product adjustStock(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Integer newQty = body.get("stockQuantity");
        if (newQty == null || newQty < 0) {
            throw new IllegalArgumentException("stockQuantity must be 0 or greater");
        }
        Product product = productRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setStockQuantity(newQty);
        return productRepository.save(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        Long businessId = tenantHelper.requireBusinessId(user);
        Product product = productRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        productRepository.delete(product);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(Product product, ProductRequest request, Long businessId) {
        product.setSku(request.getSku());
        product.setName(request.getName().trim());
        product.setCategory(request.getCategory());
        product.setCostPrice(request.getCostPrice());
        product.setSellingPrice(request.getSellingPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setReorderLevel(request.getReorderLevel() != null ? request.getReorderLevel() : 5);

        if (request.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findByIdAndBusinessId(request.getSupplierId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
            product.setSupplier(supplier);
        } else {
            product.setSupplier(null);
        }
    }
}
