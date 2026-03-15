package com.swd301.foodmarket.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShipperLocationResponse {
    Integer shipperId;
    String shipperName;
    Integer orderId;

    // Vị trí hiện tại của shipper
    Double latitude;
    Double longitude;
    LocalDateTime updatedAt;

    // ✅ Điểm lấy hàng (shop)
    Double shopLatitude;
    Double shopLongitude;

    // ✅ Điểm giao hàng (nhà buyer)
    Double destLatitude;
    Double destLongitude;
}