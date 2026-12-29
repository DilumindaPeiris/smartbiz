package com.smartbiz.service;

import com.smartbiz.entity.Business;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.repository.BusinessRepository;
import com.smartbiz.security.CustomUserDetails;
import org.springframework.stereotype.Component;

/**
 * Helper to fetch the logged-in Business Owner's Business entity.
 * Ensures every ERP operation is strictly scoped to the authenticated user's own business.
 */
@Component
public class TenantHelper {

    private final BusinessRepository businessRepository;

    public TenantHelper(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    public Long requireBusinessId(CustomUserDetails user) {
        if (user == null || user.getBusinessId() == null) {
            throw new IllegalStateException("This endpoint requires a Business Owner account.");
        }
        return user.getBusinessId();
    }

    public Business requireBusiness(CustomUserDetails user) {
        Long businessId = requireBusinessId(user);
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }
}
