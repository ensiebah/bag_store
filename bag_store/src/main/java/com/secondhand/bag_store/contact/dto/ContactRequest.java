package com.secondhand.bag_store.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactRequest {

    @NotBlank(message = "نام الزامی است")
    @Size(max = 100, message = "نام نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String name;

    @NotBlank(message = "ایمیل الزامی است")
    @Email(message = "ایمیل واردشده معتبر نیست")
    private String email;

    @NotBlank(message = "پیام الزامی است")
    @Size(max = 3000, message = "پیام نباید بیشتر از ۳۰۰۰ کاراکتر باشد")
    private String message;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
