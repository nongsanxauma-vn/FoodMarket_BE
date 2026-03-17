package com.swd301.foodmarket.dto.response;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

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
    private List<ProductMysteryResponse> products;

    private Boolean isActive;

}