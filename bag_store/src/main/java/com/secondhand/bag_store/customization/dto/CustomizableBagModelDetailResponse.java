package com.secondhand.bag_store.customization.dto;

import java.math.BigDecimal;
import java.util.List;

public class CustomizableBagModelDetailResponse {

    private long id;
    private String name;
    private String slug;
    private String description;
    private BigDecimal basePrice;
    private String baseImageUrl;
    private List<CustomizationOptionResponse> options;

    public CustomizableBagModelDetailResponse() {
    }

    public CustomizableBagModelDetailResponse(
            long id,
            String name,
            String slug,
            String description,
            BigDecimal basePrice,
            String baseImageUrl,
            List<CustomizationOptionResponse> options
    ) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.basePrice = basePrice;
        this.baseImageUrl = baseImageUrl;
        this.options = options;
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

    public String getDescription() {
        return description;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public String getBaseImageUrl() {
        return baseImageUrl;
    }

    public List<CustomizationOptionResponse> getOptions() {
        return options;
    }
}
