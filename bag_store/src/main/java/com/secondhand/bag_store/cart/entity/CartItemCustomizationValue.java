package com.secondhand.bag_store.cart.entity;

import com.secondhand.bag_store.common.entity.BaseEntity;
import com.secondhand.bag_store.customization.entity.CustomizationOptionValue;
import jakarta.persistence.*;

/**
 * یک گزینه‌ی انتخاب‌شده برای یک آیتم سفارشیِ سبد خرید. یک کیف
 * سفارشی معمولاً چند تا از این‌ها دارد (مثلاً یکی برای رنگ، یکی
 * برای آهنی‌آلات، یکی برای دسته). قیمت و نام هرکدام از خودِ
 * {@link CustomizationOptionValue} خوانده می‌شود، نه اینکه اینجا
 * تکرار شود - دقیقاً مثل اینکه CartItem قیمت واریانت را ذخیره
 * نمی‌کند و هر بار زنده محاسبه‌اش می‌کند.
 */
@Entity
@Table(
        name = "cart_item_customization_values",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_cart_item_customization_value",
                        columnNames = {"cart_item_id", "option_value_id"}
                )
        }
)
public class CartItemCustomizationValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_item_id", nullable = false)
    private CartItem cartItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_value_id", nullable = false)
    private CustomizationOptionValue optionValue;

    public CartItemCustomizationValue() {
    }

    public CartItem getCartItem() {
        return cartItem;
    }

    public void setCartItem(CartItem cartItem) {
        this.cartItem = cartItem;
    }

    public CustomizationOptionValue getOptionValue() {
        return optionValue;
    }

    public void setOptionValue(CustomizationOptionValue optionValue) {
        this.optionValue = optionValue;
    }
}
