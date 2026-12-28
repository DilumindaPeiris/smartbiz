package com.smartbiz.dto.auth;

/**
 * Returned after successful login or registration.
 * Contains the JWT token plus basic user & business profile details for the UI.
 */
public class AuthResponse {

    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private Long businessId;
    private String businessName;

    public AuthResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            String role,
            Long businessId,
            String businessName
    ) {
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.businessId = businessId;
        this.businessName = businessName;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public String getBusinessName() {
        return businessName;
    }
}
