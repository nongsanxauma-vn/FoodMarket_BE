package com.swd301.foodmarket.mapper;

import com.swd301.foodmarket.dto.response.NotificationResponse;
import com.swd301.foodmarket.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(source = "admin.id", target = "adminId")
    @Mapping(source = "admin.fullName", target = "adminName") // Hoặc fullName tùy entity User của bạn
    @Mapping(source = "shopOwner.id", target = "shopOwnerId")
    @Mapping(source = "shopOwner.fullName", target = "shopOwnerName")
    @Mapping(source = "buyer.id", target = "buyerId")
    @Mapping(source = "buyer.fullName", target = "buyerName")
    NotificationResponse toResponse(Notification notification);
}