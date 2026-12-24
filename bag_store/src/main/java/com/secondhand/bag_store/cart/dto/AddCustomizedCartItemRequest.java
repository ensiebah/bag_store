package com.secondhand.bag_store.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * درخواست افزودن یک کیفِ سفارشی‌سازی‌شده به سبد خرید. برخلاف
 * {@link CartItemRequest} که یک variantId ساده می‌گیرد، اینجا مدل کیف
 * و لیست مقادیرِ انتخاب‌شده (یک مقدار برای هرکدام از گزینه‌های آن مدل،
 * مثل رنگ/آهنی‌آلات/دسته) فرستاده می‌شود. سرویس همه‌ی این‌ها را در
 * برابر دیتابیس اعتبارسنجی می‌کند - هیچ‌کدام از این آی‌دی‌ها به‌عنوان
 * درست فرض نمی‌شوند.
 */
public class AddCustomizedCartItemRequest {

    @NotNull(message = "انتخاب مدل کیف الزامی است")
    private Long modelId;

    @NotEmpty(message = "حداقل یک گزینه باید انتخاب شود")
    private List<Long> optionValueIds;

    @NotNull(message = "تعداد الزامی است")
    @Min(value = 1, message = "تعداد باید حداقل ۱ باشد")
    private Integer quantity;

    public AddCustomizedCartItemRequest() {
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public List<Long> getOptionValueIds() {
        return optionValueIds;
    }

    public void setOptionValueIds(List<Long> optionValueIds) {
        this.optionValueIds = optionValueIds;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
