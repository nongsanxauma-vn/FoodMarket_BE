package com.swd301.foodmarket.dto.request;

import com.swd301.foodmarket.enums.ProductStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductUpdateRequest {

    Long productId;

    Long shopId;
    Long categoryId;

    String productName;
    String unit;
    double sellingPrice;
    Integer stockQuantity;
    String description;
    ProductStatus status;
    String imageUrl;
}
