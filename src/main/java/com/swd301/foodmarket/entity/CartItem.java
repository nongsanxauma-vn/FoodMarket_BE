package com.swd301.foodmarket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    private Cart cart;

    @ManyToOne
    private Product product;         // null nếu là mystery box

    @ManyToOne
    @JoinColumn(name = "mystery_box_id")
    private MysteryBox mysteryBox;   // ← THÊM MỚI, null nếu là product thường

    private Integer quantity;
}
