package com.secondhand.bag_store.customization.entity;

import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customization_options")
public class CustomizationOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CustomizableBagModel model;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CustomizationOptionType type;

    // Which visual layer slot this option paints (e.g. "body",
    // "hardware", "strap"). Combined with displayOrder, this is what
    // lets the frontend stack the right layer images in the right
    // order for the live preview.
    @Column(nullable = false, length = 50)
    private String layerKey;

    @Column(nullable = false)
    private int displayOrder = 0;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "option", fetch = FetchType.LAZY)
    private List<CustomizationOptionValue> values = new ArrayList<>();

    public CustomizationOption() {
    }

    public CustomizableBagModel getModel() {
        return model;
    }

    public void setModel(CustomizableBagModel model) {
        this.model = model;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CustomizationOptionType getType() {
        return type;
    }

    public void setType(CustomizationOptionType type) {
        this.type = type;
    }

    public String getLayerKey() {
        return layerKey;
    }

    public void setLayerKey(String layerKey) {
        this.layerKey = layerKey;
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

    public List<CustomizationOptionValue> getValues() {
        return values;
    }

    public void setValues(List<CustomizationOptionValue> values) {
        this.values = values;
    }
}
