package com.secondhand.bag_store.product.entity;
import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "product_variants",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_variant_sku", columnNames = "sku")
        }
)
public class ProductVariant extends BaseEntity{


    @Column(nullable = false, length = 100)
    private String sku;

    @Column(length = 50)
    private String color;

    /**
     * کد رنگ (hex) همین واریانت که ادمین از پالت انتخاب می‌کند.
     * چون یک محصول می‌تواند چند رنگ داشته باشد، کد رنگ باید روی
     * واریانت باشد نه روی محصول.
     */
    @Column(length = 9)
    private String colorHex;

    @Column(length = 50)
    private String size;

    @Column(precision = 15, scale = 2)
    private BigDecimal additionalPrice;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public ProductVariant() {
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

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
