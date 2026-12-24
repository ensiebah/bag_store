package com.secondhand.bag_store.coupon.dto;

import java.time.LocalDateTime;

/**
 * Read-only view of a coupon redemption. There's no CouponUsageRequest
 * because the Service creates these itself during checkout - a client
 * never submits a CouponUsage directly.
 */
public class CouponUsageResponse {

    private long id;
    private String couponCode;
    private Long userId;
    private Long orderId;
    private LocalDateTime createdAt;

    public CouponUsageResponse() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}