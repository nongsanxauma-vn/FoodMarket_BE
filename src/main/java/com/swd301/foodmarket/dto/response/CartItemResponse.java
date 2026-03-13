package com.swd301.foodmarket.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponse {
    private Integer productId;        // null nếu là mystery box
    private Integer mysteryBoxId;     // ← THÊM MỚI, null nếu là product thường
    private String  productName;      // tên sản phẩm HOẶC tên túi mù (boxType)
    private Integer quantity;
    private BigDecimal price;
    private String  imageUrl;
    private String  shopName;
    private String  itemType;
}
