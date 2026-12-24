package com.secondhand.bag_store.product.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantRequest {
    @NotBlank(message = "کد SKU الزامی است")
    @Size(max = 100, message = "کد SKU نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String sku;

    @Size(max = 50, message = "رنگ نباید بیشتر از ۵۰ کاراکتر باشد")
    private String color;

    @jakarta.validation.constraints.Pattern(
            regexp = "^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})$|^$",
            message = "کد رنگ باید به شکل hex باشد (مثال: #6b4f3a)"
    )
    private String colorHex;

    @Size(max = 50, message = "سایز نباید بیشتر از ۵۰ کاراکتر باشد")
    private String size;

    private BigDecimal additionalPrice;

    @NotNull(message = "موجودی الزامی است")
    @Min(value = 0, message = "موجودی نمی‌تواند منفی باشد")
    private Integer stock;

    private boolean active = true;
}
