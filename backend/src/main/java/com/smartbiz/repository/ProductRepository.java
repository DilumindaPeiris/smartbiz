package com.smartbiz.repository;

import com.smartbiz.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByBusinessIdOrderByNameAsc(Long businessId);
    Optional<Product> findByIdAndBusinessId(Long id, Long businessId);
    long countByBusinessId(Long businessId);

    @Query("SELECT p FROM Product p WHERE p.business.id = :businessId AND p.stockQuantity <= p.reorderLevel ORDER BY p.stockQuantity ASC")
    List<Product> findLowStockProducts(@Param("businessId") Long businessId);
}
