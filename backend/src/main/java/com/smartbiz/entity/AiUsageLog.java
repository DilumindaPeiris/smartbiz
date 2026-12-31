package com.smartbiz.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Records every OpenAI request made by a business so the Admin Panel
 * can monitor platform AI usage and token consumption.
 */
@Entity
@Table(name = "ai_usage_logs")
public class AiUsageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id")
    private Long businessId;

    @Column(length = 150)
    private String businessName;

    @Column(name = "user_id")
    private Long userId;

    @Column(length = 150)
    private String userEmail;

    @Column(nullable = false, length = 50)
    private String featureType; // INSIGHTS, EMAIL, INVOICE_SUMMARY, MARKETING_POST

    @Column(nullable = false, length = 1000)
    private String promptPreview;

    @Column(length = 50)
    private String model;

    @Column(nullable = false)
    private Integer tokensUsed = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getFeatureType() { return featureType; }
    public void setFeatureType(String featureType) { this.featureType = featureType; }

    public String getPromptPreview() { return promptPreview; }
    public void setPromptPreview(String promptPreview) { this.promptPreview = promptPreview; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getTokensUsed() { return tokensUsed; }
    public void setTokensUsed(Integer tokensUsed) { this.tokensUsed = tokensUsed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
