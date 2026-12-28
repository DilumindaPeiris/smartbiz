package com.smartbiz.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Subscription plans managed by the Admin Panel (e.g., FREE, PRO, ENTERPRISE).
 */
@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyPrice;

    @Column(nullable = false)
    private Integer aiMonthlyLimit;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    public SubscriptionPlan() {
    }

    public SubscriptionPlan(String name, BigDecimal monthlyPrice, Integer aiMonthlyLimit, String description) {
        this.name = name;
        this.monthlyPrice = monthlyPrice;
        this.aiMonthlyLimit = aiMonthlyLimit;
        this.description = description;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    public Integer getAiMonthlyLimit() {
        return aiMonthlyLimit;
    }

    public void setAiMonthlyLimit(Integer aiMonthlyLimit) {
        this.aiMonthlyLimit = aiMonthlyLimit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
