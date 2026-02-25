package com.swd301.foodmarket.dto.response;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MysteryBoxResponse {

    private Integer id;

    private String boxType;

    private String imageUrl;

    private BigDecimal price;

    private String description;

    private String note;

    private Integer shopOwnerId;
}