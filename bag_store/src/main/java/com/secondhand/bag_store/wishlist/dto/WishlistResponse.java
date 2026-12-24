package com.secondhand.bag_store.wishlist.dto;

import java.util.ArrayList;
import java.util.List;

public class WishlistResponse {

    private long id;
    private List<WishlistItemResponse> items = new ArrayList<>();

    public WishlistResponse() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public List<WishlistItemResponse> getItems() {
        return items;
    }

    public void setItems(List<WishlistItemResponse> items) {
        this.items = items;
    }
}