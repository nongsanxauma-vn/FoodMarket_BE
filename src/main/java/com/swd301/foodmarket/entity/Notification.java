package com.swd301.foodmarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "not_id")
    Integer id;

    // ================= RELATIONSHIPS =================

    @ManyToOne
    @JoinColumn(name = "admin_id")
    @JsonIgnore
    User admin;

    @ManyToOne
    @JoinColumn(name = "shop_owner_id")
    @JsonIgnore
    User shopOwner;

    @ManyToOne
    @JoinColumn(name = "buyer_id")
    @JsonIgnore
    User buyer;

    // ================= DATA =================

    @Column(length = 50, nullable = false)
    String title;

    @Column(columnDefinition = "TEXT")
    String message;

    @Column(length = 500)
    String evidence;

    @Column(name = "create_at")
    LocalDateTime createAt;

    // Lưu danh sách role nhận, cách nhau bởi dấu phẩy: "BUYER,SHIPPER" hoặc "BUYER,SHOP_OWNER,SHIPPER"
    // Hoặc lưu userId cụ thể khi gửi 1-1: "USER_123"
    @Column(name = "receiver_type", length = 100)
    String receiverType;

    // Trạng thái đã đọc (cho FE toggle true/false)
    @Column(name = "is_read")
    @Builder.Default
    Boolean isRead = false;

    @PrePersist
    void onCreate() {
        createAt = LocalDateTime.now();
        if (isRead == null) {
            isRead = false;
        }
    }
}