package com.secondhand.bag_store.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @Size(max = 50, message = "نام نباید بیشتر از ۵۰ کاراکتر باشد")
    private String firstName;

    @Size(max = 50, message = "نام خانوادگی نباید بیشتر از ۵۰ کاراکتر باشد")
    private String lastName;

    @Email(message = "ایمیل واردشده معتبر نیست")
    @Size(max = 150, message = "ایمیل نباید بیشتر از ۱۵۰ کاراکتر باشد")
    private String email;

    @Size(max = 20, message = "شماره تماس نباید بیشتر از ۲۰ کاراکتر باشد")
    private String phone;
}
