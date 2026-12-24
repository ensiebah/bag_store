package com.secondhand.bag_store.user.dto;

import jakarta.validation.constraints.Email;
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
/**
 * What the client sends to POST /api/auth/register.
 * We never accept a "role" here - every self-registered user becomes
 * USER; only an admin endpoint can promote someone to ADMIN later.
 */
public class RegisterRequest {
    @NotBlank(message = "نام الزامی است")
    @Size(max = 50, message = "نام نباید بیشتر از ۵۰ کاراکتر باشد")
    private String firstName;

    @NotBlank(message = "نام خانوادگی الزامی است")
    @Size(max = 50, message = "نام خانوادگی نباید بیشتر از ۵۰ کاراکتر باشد")
    private String lastName;

    @NotBlank(message = "ایمیل الزامی است")
    @Email(message = "ایمیل واردشده معتبر نیست")
    @Size(max = 150, message = "ایمیل نباید بیشتر از ۱۵۰ کاراکتر باشد")
    private String email;

    @Size(max = 20, message = "شماره تماس نباید بیشتر از ۲۰ کاراکتر باشد")
    private String phone;

    @NotBlank(message = "رمز عبور الزامی است")
    @Size(min = 8, message = "رمز عبور باید حداقل ۸ کاراکتر باشد")
    private String password;

}