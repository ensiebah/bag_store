package com.secondhand.bag_store.adress.entity;
import com.secondhand.bag_store.common.entity.BaseEntity;
import com.secondhand.bag_store.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "addresses")
public class Address extends BaseEntity{
    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 100)
    private String province;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(nullable = false, length = 20)
    private String postalCode;

    @Column(length = 50)
    private String buildingNumber;

    @Column(length = 50)
    private String unit;

    @Column(nullable = false)
    private boolean defaultAddress = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


}
