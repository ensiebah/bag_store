package com.secondhand.bag_store.adress.dto;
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
public class AddressRequest {
    @NotBlank(message = "عنوان آدرس الزامی است")
    @Size(max = 100, message = "عنوان آدرس نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String title;

    @NotBlank(message = "استان الزامی است")
    @Size(max = 100, message = "نام استان نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String province;

    @NotBlank(message = "شهر الزامی است")
    @Size(max = 100, message = "نام شهر نباید بیشتر از ۱۰۰ کاراکتر باشد")
    private String city;

    @NotBlank(message = "آدرس الزامی است")
    @Size(max = 500, message = "آدرس نباید بیشتر از ۵۰۰ کاراکتر باشد")
    private String address;

    @NotBlank(message = "کد پستی الزامی است")
    @Size(max = 20, message = "کد پستی نباید بیشتر از ۲۰ کاراکتر باشد")
    private String postalCode;

    @Size(max = 50, message = "پلاک نباید بیشتر از ۵۰ کاراکتر باشد")
    private String buildingNumber;

    @Size(max = 50, message = "واحد نباید بیشتر از ۵۰ کاراکتر باشد")
    private String unit;

    private boolean defaultAddress;
}