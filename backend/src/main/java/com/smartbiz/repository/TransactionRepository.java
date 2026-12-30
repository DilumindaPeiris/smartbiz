package com.smartbiz.repository;

import com.smartbiz.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByBusinessIdOrderByTransactionDateDescCreatedAtDesc(Long businessId);
    Optional<Transaction> findByIdAndBusinessId(Long id, Long businessId);
    List<Transaction> findByBusinessIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long businessId, LocalDate from, LocalDate to
    );
}
