package com.swd301.foodmarket.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShipperLocationRequest {

    @NotNull(message = "ORDER_ID_REQUIRED")
    Integer orderId;

    @NotNull(message = "LATITUDE_REQUIRED")
    Double latitude;

    @NotNull(message = "LONGITUDE_REQUIRED")
    Double longitude;
}