package com.swd301.foodmarket.dto.request;

import lombok.Data;

import java.math.BigDecimal;

// dto/request/MysteryBoxUpdateRequest.java
@Data
public class MysteryBoxUpdateRequest {
    private String boxType;
    private BigDecimal price;
    private String description;
    private String note;
}
