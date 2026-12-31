package com.smartbiz.dto.admin;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Payload used by Admin to create or update a subscription/pricing plan.
 */
public class SubscriptionPlanRequest {

    @NotBlank(message = "Plan name is required")
    private String name;

    @NotNull(message = "Monthly price is required")
    @DecimalMin(value = "0.00", message = "Monthly price cannot be negative")
    private BigDecimal monthlyPrice;

    @NotNull(message = "AI monthly limit is required")
    @Min(value = 0, message = "AI monthly limit cannot be negative")
    private Integer aiMonthlyLimit;

    private String description;

    private Boolean active = true;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }

    public Integer getAiMonthlyLimit() { return aiMonthlyLimit; }
    public void setAiMonthlyLimit(Integer aiMonthlyLimit) { this.aiMonthlyLimit = aiMonthlyLimit; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
