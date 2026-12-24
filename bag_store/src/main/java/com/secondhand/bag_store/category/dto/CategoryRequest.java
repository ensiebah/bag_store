package com.secondhand.bag_store.category.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "نام دسته‌بندی الزامی است")
    @Size(max = 100, message = "نام دسته‌بندی نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String name;

    @NotBlank(message = "اسلاگ الزامی است")
    @Size(max = 120, message = "اسلاگ نباید بیشتر از ۱۲۰ کاراکتر باشد")
    private String slug;

    @Size(max = 500, message = "توضیحات نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String description;

    @Size(max = 500, message = "آدرس تصویر نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String imageUrl;

    // null = top-level category
    private Long parentId;

    private boolean active = true;

}
