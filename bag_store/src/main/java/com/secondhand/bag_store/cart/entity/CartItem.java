package com.secondhand.bag_store.cart.entity;
import com.secondhand.bag_store.common.entity.BaseEntity;
import com.secondhand.bag_store.customization.entity.CustomizableBagModel;
import com.secondhand.bag_store.product.entity.ProductVariant;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cart_items")
public class CartItem extends BaseEntity{
    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    // یک آیتم سبد خرید یا یک واریانت محصول عادی است (این فیلد) یا
    // یک کیف سفارشی‌سازی‌شده (دو فیلد پایین‌تر) - هیچ‌وقت هر دو یا
    // هیچ‌کدام. این قانون در دیتابیس هم با CHECK constraint
    // (V7__add_cart_customization.sql) و هم در CartService اعمال
    // می‌شود.
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "variant_id", nullable = true)
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "customized_model_id", nullable = true)
    private CustomizableBagModel customizedModel;

    @OneToMany(
            mappedBy = "cartItem",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CartItemCustomizationValue> customizationValues = new ArrayList<>();

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public CustomizableBagModel getCustomizedModel() {
        return customizedModel;
    }

    public void setCustomizedModel(CustomizableBagModel customizedModel) {
        this.customizedModel = customizedModel;
    }

    public List<CartItemCustomizationValue> getCustomizationValues() {
        return customizationValues;
    }

    public void setCustomizationValues(List<CartItemCustomizationValue> customizationValues) {
        this.customizationValues = customizationValues;
    }

    /** true اگر این آیتم یک کیف سفارشی باشد، نه یک واریانت محصول عادی. */
    public boolean isCustomized() {
        return customizedModel != null;
    }

    public CartItem() {
    }
}
