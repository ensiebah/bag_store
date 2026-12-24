package com.secondhand.bag_store.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotNull(message = "شناسه محصول الزامی است")
    private Long productId;

    @NotNull(message = "امتیاز الزامی است")
    @Min(value = 1, message = "امتیاز باید بین ۱ تا ۵ باشد")
    @Max(value = 5, message = "امتیاز باید بین ۱ تا ۵ باشد")
    private Integer rating;

    @Size(max = 150, message = "عنوان نظر نباید بیشتر از ۱۵۰ کاراکتر باشد")
    private String title;

    @NotBlank(message = "متن نظر الزامی است")
    private String comment;

    public ReviewRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}