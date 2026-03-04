package com.swd301.foodmarket.dto.request;


import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuildComboCreationRequest {
    String comboName;

    BigDecimal discountPrice;

    String description;

    String type;

    List<ProductComboRequest> items;
}
