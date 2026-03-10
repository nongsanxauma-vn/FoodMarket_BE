package com.swd301.foodmarket.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShipperLocationRequest {

    // Bỏ @NotNull ở đây vì khi gpsOff=true thì latitude/longitude sẽ là null
    Integer orderId;

    Double latitude;

    Double longitude;

    // ✅ Flag báo hiệu shipper tắt GPS
    Boolean gpsOff;
}