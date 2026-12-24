package com.secondhand.bag_store.customization.entity;

import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "customization_option_values")
public class CustomizationOptionValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_id", nullable = false)
    private CustomizationOption option;

    @Column(nullable = false, length = 100)
    private String name;

    // Only meaningful for COLOR-type options, e.g. "#5C3A21" - lets
    // the frontend show a swatch even before the layer image loads.
    @Column(length = 20)
    private String colorHex;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal additionalPrice = BigDecimal.ZERO;

    // The layer image this value contributes to the live preview -
    // this is the core of the layer-based system: picking this value
    // just swaps this one image into its option's layer slot.
    @Column(length = 500)
    private String layerImageUrl;

    @Column(nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false)
    private boolean active = true;

    public CustomizationOptionValue() {
    }

    public CustomizationOption getOption() {
        return option;
    }

    public void setOption(CustomizationOption option) {
        this.option = option;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }

    public String getLayerImageUrl() {
        return layerImageUrl;
    }

    public void setLayerImageUrl(String layerImageUrl) {
        this.layerImageUrl = layerImageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
