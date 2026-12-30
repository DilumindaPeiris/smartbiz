package com.smartbiz.repository;

import com.smartbiz.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByBusinessIdOrderByIssuedAtDesc(Long businessId);
    Optional<Invoice> findByIdAndBusinessId(Long id, Long businessId);
    long countByBusinessId(Long businessId);
}
