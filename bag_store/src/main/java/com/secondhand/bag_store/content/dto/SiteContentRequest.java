package com.secondhand.bag_store.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SiteContentRequest {

    @NotBlank(message = "عنوان الزامی است")
    @Size(max = 200, message = "عنوان نباید بیشتر از ۲۰۰ کاراکتر باشد")
    private String title;

    @NotBlank(message = "متن صفحه الزامی است")
    @Size(max = 20000, message = "متن صفحه خیلی طولانی است")
    private String body;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
