package com.secondhand.bag_store.product.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageRequest {
    @NotBlank(message = "آدرس تصویر الزامی است")
    @Size(max = 500, message = "آدرس تصویر نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String imageUrl;

    private Integer displayOrder = 0;
    private boolean mainImage = false;
}
