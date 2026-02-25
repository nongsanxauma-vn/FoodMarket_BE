package com.swd301.foodmarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.swd301.foodmarket.enums.WithdrawRequestStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "withdraw_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WithdrawRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    Integer id;

    // ================= RELATIONSHIPS =================

    @ManyToOne
    @JoinColumn(name = "admin_id")
    @JsonIgnore
    User admin;

    @ManyToOne
    @JoinColumn(name = "wallet_id")
    @JsonIgnore
    Wallet wallet;

    @OneToMany(mappedBy = "withdrawRequest")
    @JsonIgnore
    List<Payment> payments;

    // ================= DATA =================

    @Column(length = 255)
    String reason;

    @Column(length = 255)
    String adminNote;

    LocalDateTime processedAt;

    @Enumerated(EnumType.STRING)
    WithdrawRequestStatus status;

    @Column(nullable = false, precision = 18, scale = 2)
    BigDecimal amount;
}
