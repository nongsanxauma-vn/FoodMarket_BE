package com.swd301.foodmarket.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuildPlanResponse {

    Integer id;

    Integer buyerId;

    String planName;

    String planType;

    BigDecimal targetBudget;

    List<BuildPlanItemResponse> items;
}