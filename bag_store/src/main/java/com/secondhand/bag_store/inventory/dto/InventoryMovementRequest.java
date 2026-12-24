package com.secondhand.bag_store.inventory.dto;

import com.secondhand.bag_store.inventory.entity.InventoryMovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Admin-only: manually recording a stock change (e.g. a correction
 * or a new purchase from a supplier). SALE/RETURN movements are
 * normally created automatically by OrderService, not through this DTO.
 */
public class InventoryMovementRequest {

    @NotNull(message = "شناسه گزینه محصول الزامی است")
    private Long variantId;

    @NotNull(message = "نوع تغییر موجودی الزامی است")
    private InventoryMovementType type;

    @NotNull(message = "تعداد الزامی است")
    private Integer quantity;

    @Size(max = 500, message = "دلیل نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String reason;

    public InventoryMovementRequest() {
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public InventoryMovementType getType() {
        return type;
    }

    public void setType(InventoryMovementType type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}