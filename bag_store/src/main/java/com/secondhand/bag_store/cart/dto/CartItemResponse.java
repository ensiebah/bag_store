package com.secondhand.bag_store.cart.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartItemResponse {

    private long id;
    private Long variantId;
    private String productName;
    private String sku;
    private String color;
    private String size;
    private BigDecimal unitPrice; // Product.price + ProductVariant.additionalPrice, computed by the service
    private Integer quantity;
    private BigDecimal lineTotal; // unitPrice * quantity, computed by the service

    // پر می‌شود فقط وقتی این آیتم یک کیفِ سفارشی‌سازی‌شده باشد
    // (یعنی variantId خالی است). فرانت‌اند با چک کردن customizedModelId
    // می‌فهمد کدام حالت را باید نمایش بدهد.
    private Long customizedModelId;
    private String customizedModelName;
    private String customizedModelSlug;
    private List<CartItemCustomizationSelectionResponse> customizations = new ArrayList<>();

    public CartItemResponse() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public Long getCustomizedModelId() {
        return customizedModelId;
    }

    public void setCustomizedModelId(Long customizedModelId) {
        this.customizedModelId = customizedModelId;
    }

    public String getCustomizedModelName() {
        return customizedModelName;
    }

    public void setCustomizedModelName(String customizedModelName) {
        this.customizedModelName = customizedModelName;
    }

    public String getCustomizedModelSlug() {
        return customizedModelSlug;
    }

    public void setCustomizedModelSlug(String customizedModelSlug) {
        this.customizedModelSlug = customizedModelSlug;
    }

    public List<CartItemCustomizationSelectionResponse> getCustomizations() {
        return customizations;
    }

    public void setCustomizations(List<CartItemCustomizationSelectionResponse> customizations) {
        this.customizations = customizations;
    }
}