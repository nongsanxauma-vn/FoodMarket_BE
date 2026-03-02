package com.swd301.foodmarket.dto.request;


import com.swd301.foodmarket.enums.ProductStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductCreationRequest {
    @Column(name = "product_name", nullable = false)
    String productName;

    @Column(length = 50)
    String unit;

    @Column(precision = 18, scale = 2)
    BigDecimal sellingPrice;

    Integer stockQuantity;

    @Column(length = 500)
    String description;

    @Column(length = 500)
    String imageUrl;

    Integer categoryId;
}
