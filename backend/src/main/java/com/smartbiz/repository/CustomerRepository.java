package com.smartbiz.repository;

import com.smartbiz.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByBusinessIdOrderByCreatedAtDesc(Long businessId);
    Optional<Customer> findByIdAndBusinessId(Long id, Long businessId);
    long countByBusinessId(Long businessId);
}
