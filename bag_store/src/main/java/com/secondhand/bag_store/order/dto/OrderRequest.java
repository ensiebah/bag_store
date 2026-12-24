package com.secondhand.bag_store.order.dto;

import jakarta.validation.constraints.NotNull;

/**
 * What the client sends to place an order (checkout).
 * Note there's no "items" field: the Service reads the items straight
 * from the user's current Cart - the client can't dictate what's in
 * the order, only which address to ship to (and optionally a coupon).
 */
public class OrderRequest {

    @NotNull(message = "انتخاب آدرس الزامی است")
    private Long addressId;

    private String couponCode; // optional

    public OrderRequest() {
    }

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }
}