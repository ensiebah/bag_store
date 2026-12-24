package com.secondhand.bag_store.customization.dto;

import java.math.BigDecimal;

public class CustomizationOptionValueResponse {

    private long id;
    private String name;
    private String colorHex;
    private BigDecimal additionalPrice;
    private String layerImageUrl;
    private int displayOrder;

    public CustomizationOptionValueResponse() {
    }

    public CustomizationOptionValueResponse(
            long id,
            String name,
            String colorHex,
            BigDecimal additionalPrice,
            String layerImageUrl,
            int displayOrder
    ) {
        this.id = id;
        this.name = name;
        this.colorHex = colorHex;
        this.additionalPrice = additionalPrice;
        this.layerImageUrl = layerImageUrl;
        this.displayOrder = displayOrder;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getColorHex() {
        return colorHex;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public String getLayerImageUrl() {
        return layerImageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
