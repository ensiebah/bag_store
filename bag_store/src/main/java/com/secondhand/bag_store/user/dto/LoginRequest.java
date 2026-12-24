package com.secondhand.bag_store.user.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank(message = "ایمیل الزامی است")
    @Email(message = "ایمیل واردشده معتبر نیست")
    private String email;

    @NotBlank(message = "رمز عبور الزامی است")
    private String password;
}