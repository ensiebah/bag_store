package com.secondhand.bag_store.customization.dto;

import com.secondhand.bag_store.customization.entity.CustomizationOptionType;

import java.util.List;

public class CustomizationOptionResponse {

    private long id;
    private String name;
    private CustomizationOptionType type;
    private String layerKey;
    private int displayOrder;
    private List<CustomizationOptionValueResponse> values;

    public CustomizationOptionResponse() {
    }

    public CustomizationOptionResponse(
            long id,
            String name,
            CustomizationOptionType type,
            String layerKey,
            int displayOrder,
            List<CustomizationOptionValueResponse> values
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.layerKey = layerKey;
        this.displayOrder = displayOrder;
        this.values = values;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CustomizationOptionType getType() {
        return type;
    }

    public String getLayerKey() {
        return layerKey;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public List<CustomizationOptionValueResponse> getValues() {
        return values;
    }
}
