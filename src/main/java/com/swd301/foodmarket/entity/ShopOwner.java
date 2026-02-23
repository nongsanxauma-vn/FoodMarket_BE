package com.swd301.foodmarket.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "shop_owner")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShopOwner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shop_id")
    Long shopId;

    @Column(name = "wallet_id")
    Long walletId;

    @Column(name = "shop_name", length = 255, nullable = false)
    String shopName;

    @Column(length = 100)
    String email;

    @Column(length = 255)
    String address;

    @Column(name = "phone_number", length = 15)
    String phoneNumber;

    @Column(name = "bank_account")
    Integer bankAccount;

    @Column(name = "rating_average")
    Integer ratingAverage;

    @Column(length = 500)
    String description;

    @Column(name = "logo_url", length = 500)
    String logoUrl;

    @Column(length = 500)
    String achievement;
}
