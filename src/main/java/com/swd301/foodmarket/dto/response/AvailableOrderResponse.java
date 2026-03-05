package com.swd301.foodmarket.dto.response;

import com.swd301.foodmarket.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AvailableOrderResponse {
    Integer orderId;
    String shopName;
    String shopAddress;
    String shippingAddress;
    String recipientName;
    String recipientPhone;
    BigDecimal shippingFee;
    BigDecimal totalAmount;
    OrderStatus status;
    LocalDateTime createdAt;
    LocalDateTime estimatedDeliveryDate;

    // ✅ MỚI: khoảng cách từ shipper tới điểm giao hàng (km)
    Double distanceKm;
}