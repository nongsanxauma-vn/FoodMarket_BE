package com.swd301.foodmarket.entity;

import jakarta.persistence.*;
import lombok.*;
import com.swd301.foodmarket.enums.ProductStatus;


@Entity
@Table(name = "product")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    Long productId;

    @ManyToOne
    @JoinColumn(name = "shop_id", nullable = false)
    ShopOwner shopOwner;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    Category category;

    @Column(name = "product_name", length = 255, nullable = false)
    String productName;

    @Column(length = 50)
    String unit;

    @Column(nullable = false)
    double sellingPrice;

    @Column(name = "stock_quantity")
    Integer stockQuantity;

    @Column(length = 500)
    String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    ProductStatus status;

    @Column(name = "image_url", length = 500)
    String imageUrl;
}
