package com.swd301.foodmarket.entity;

import com.swd301.foodmarket.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipperProfile {

    @Id
    private int userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    private String license;
    private String vehicleNumber;

    @Enumerated(EnumType.STRING)
    private UserStatus status;
}
