package com.swd301.foodmarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.swd301.foodmarket.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    Integer id;

    // ================= RELATIONSHIPS =================

    // Buyer
    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    @JsonIgnore
    User buyer;

    // Shop Owner
    @ManyToOne
    @JoinColumn(name = "shop_owner_id", nullable = false)
    @JsonIgnore
    User shopOwner;

    // Shipper
    @ManyToOne
    @JoinColumn(name = "shipper_id")
    @JsonIgnore
    User shipper;

    // Order → Details
    @OneToMany(mappedBy = "order")
    @JsonIgnore
    List<OrderDetail> orderDetails;

    // Order → Mystery boxes
    @OneToMany(mappedBy = "order")
    @JsonIgnore
    List<MysteryBox> mysteryBoxes;

    // Order → Build combos
    @OneToMany(mappedBy = "order")
    @JsonIgnore
    List<BuildCombo> buildCombos;

    // Order → Payments
    @OneToMany(mappedBy = "order")
    @JsonIgnore
    List<Payment> payments;

    // ================= DATA =================

    @Column(name = "shipping_fee", precision = 18, scale = 2)
    BigDecimal shippingFee;

    @Column(name = "recipient_name", length = 50)
    String recipientName;

    @Column(name = "recipient_phone", length = 20)
    String recipientPhone;

    @Column(name = "shipping_address", length = 255)
    String shippingAddress;

    LocalDateTime estimatedDeliveryDate;

    @Column(length = 500)
    String note;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    OrderStatus status;

    LocalDateTime createdAt;

    @Column(precision = 18, scale = 2)
    BigDecimal totalAmount;

    @Column(length = 50)
    String paymentMethod;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
