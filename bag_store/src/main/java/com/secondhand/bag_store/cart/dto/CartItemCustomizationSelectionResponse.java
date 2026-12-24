package com.secondhand.bag_store.cart.dto;

import java.math.BigDecimal;

/**
 * یک ردیف از ریزحساب سفارشی‌سازیِ یک آیتم سبد خرید - مثلاً
 * «آهنی‌آلات: طلایی (+۲۰۰,۰۰۰ تومان)». برای نمایش در صفحه‌ی سبد خرید
 * استفاده می‌شود تا مشخص باشد دقیقاً چه چیزی انتخاب شده.
 */
public class CartItemCustomizationSelectionResponse {

    private long optionId;
    private String optionName;
    private long valueId;
    private String valueName;
    private String colorHex;
    private BigDecimal additionalPrice;

    public CartItemCustomizationSelectionResponse() {
    }

    public CartItemCustomizationSelectionResponse(
            long optionId,
            String optionName,
            long valueId,
            String valueName,
            String colorHex,
            BigDecimal additionalPrice
    ) {
        this.optionId = optionId;
        this.optionName = optionName;
        this.valueId = valueId;
        this.valueName = valueName;
        this.colorHex = colorHex;
        this.additionalPrice = additionalPrice;
    }

    public long getOptionId() {
        return optionId;
    }

    public String getOptionName() {
        return optionName;
    }

    public long getValueId() {
        return valueId;
    }

    public String getValueName() {
        return valueName;
    }

    public String getColorHex() {
        return colorHex;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }
}
