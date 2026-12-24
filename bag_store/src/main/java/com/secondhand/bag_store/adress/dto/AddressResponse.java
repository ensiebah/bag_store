package com.secondhand.bag_store.adress.dto;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private long id;
    private String title;
    private String province;
    private String city;
    private String address;
    private String postalCode;
    private String buildingNumber;
    private String unit;
    private boolean defaultAddress;
    private LocalDateTime createdAt;

}
