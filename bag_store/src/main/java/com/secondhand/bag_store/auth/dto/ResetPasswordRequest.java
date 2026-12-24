package com.secondhand.bag_store.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {

    @NotBlank(message = "توکن الزامی است")
    private String token;

    @NotBlank(message = "رمز عبور جدید الزامی است")
    @Size(min = 8, message = "رمز عبور جدید باید حداقل ۸ کاراکتر باشد")
    private String newPassword;

    public ResetPasswordRequest() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
