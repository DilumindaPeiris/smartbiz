package com.smartbiz.repository;

import com.smartbiz.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessRepository extends JpaRepository<Business, Long> {
    long countByStatus(String status);
}
