package com.secondhand.bag_store.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BlogPostRequest {

    @NotBlank(message = "عنوان مطلب الزامی است")
    @Size(max = 200, message = "عنوان نباید بیشتر از ۲۰۰ کاراکتر باشد")
    private String title;

    @NotBlank(message = "اسلاگ الزامی است")
    @Size(max = 220, message = "اسلاگ نباید بیشتر از ۲۲۰ کاراکتر باشد")
    private String slug;

    @Size(max = 500, message = "خلاصه نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String excerpt;

    @NotBlank(message = "متن مطلب الزامی است")
    private String content;

    @Size(max = 500, message = "آدرس تصویر کاور نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String coverImageUrl;

    private boolean published = false;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }
}
