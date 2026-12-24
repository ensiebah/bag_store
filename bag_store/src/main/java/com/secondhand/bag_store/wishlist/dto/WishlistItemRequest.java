package com.secondhand.bag_store.wishlist.dto;

import jakarta.validation.constraints.NotNull;

public class WishlistItemRequest {

    @NotNull(message = "شناسه محصول الزامی است")
    private Long productId;

    public WishlistItemRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}