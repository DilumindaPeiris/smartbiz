package com.smartbiz.repository;

import com.smartbiz.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByBusinessIdOrderBySaleDateDesc(Long businessId);
    Optional<Sale> findByIdAndBusinessId(Long id, Long businessId);
    List<Sale> findByBusinessIdAndSaleDateBetweenOrderBySaleDateDesc(
            Long businessId, LocalDateTime start, LocalDateTime end
    );

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s")
    BigDecimal sumAllTotalAmount();
}
