package com.secondhand.bag_store.product.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    @NotBlank(message = "نام محصول الزامی است")
    @Size(max = 200, message = "نام محصول نباید بیشتر از ۲۰۰ کاراکتر باشد")
    private String name;

    @NotBlank(message = "اسلاگ الزامی است")
    @Size(max = 220, message = "اسلاگ نباید بیشتر از ۲۲۰ کاراکتر باشد")
    private String slug;

    private String description;

    @NotNull(message = "قیمت الزامی است")
    @DecimalMin(value = "0.0", inclusive = true, message = "قیمت نمی‌تواند منفی باشد")
    private BigDecimal price;

    @DecimalMin(value = "0.0", inclusive = true, message = "قیمت با تخفیف نمی‌تواند منفی باشد")
    private BigDecimal discountedPrice;

    private boolean active = true;
    private boolean featured = false;

    @NotNull(message = "دسته‌بندی الزامی است")
    private Long categoryId;

    @Size(max = 100, message = "برند نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String brand;

    @Size(max = 100, message = "جنس نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String material;

    @Size(max = 50, message = "رنگ نباید بیشتر از ۵۰ کاراکتر باشد")
    private String color;

    @jakarta.validation.constraints.Pattern(
            regexp = "^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})$|^$",
            message = "کد رنگ باید به شکل hex باشد (مثال: #6b4f3a)"
    )
    private String colorHex;

    @Size(max = 100, message = "ابعاد نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String dimensions;

    private Double weight;
}
