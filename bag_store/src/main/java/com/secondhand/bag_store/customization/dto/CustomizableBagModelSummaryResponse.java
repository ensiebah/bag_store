package com.secondhand.bag_store.customization.dto;

import java.math.BigDecimal;

public class CustomizableBagModelSummaryResponse {

    private long id;
    private String name;
    private String slug;
    private BigDecimal basePrice;
    private String baseImageUrl;

    public CustomizableBagModelSummaryResponse() {
    }

    public CustomizableBagModelSummaryResponse(
            long id,
            String name,
            String slug,
            BigDecimal basePrice,
            String baseImageUrl
    ) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.basePrice = basePrice;
        this.baseImageUrl = baseImageUrl;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public String getBaseImageUrl() {
        return baseImageUrl;
    }
}
