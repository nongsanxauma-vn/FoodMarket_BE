package com.swd301.foodmarket.mapper;

import com.swd301.foodmarket.dto.response.OrderItemResponse;
import com.swd301.foodmarket.dto.response.OrderResponse;
import com.swd301.foodmarket.entity.MysteryBox;
import com.swd301.foodmarket.entity.Order;
import com.swd301.foodmarket.entity.OrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "items", expression = "java(mapAllItems(order))")
    OrderResponse toResponse(Order order);

    // Map sản phẩm thường → OrderItemResponse
    default OrderItemResponse toItemResponse(OrderDetail detail) {
        if (detail == null || detail.getProduct() == null) return null;
        return OrderItemResponse.builder()
                .orderDetailId(detail.getId())
                .productId(detail.getProduct().getId())
                .productName(detail.getProduct().getProductName())
                .quantity(detail.getQuantity())
                .unitPrice(detail.getUnitPrice())
                .imageUrl(detail.getProduct().getImageUrl())
                .itemType("PRODUCT")
                .build();
    }

    // Map túi mù → OrderItemResponse
    default OrderItemResponse toMysteryBoxItemResponse(MysteryBox box) {
        if (box == null) return null;
        return OrderItemResponse.builder()
                .mysteryBoxId(box.getId())
                .productName(box.getBoxType())
                .quantity(1) // mỗi mystery box = 1 đơn vị trong order
                .unitPrice(box.getPrice())
                .imageUrl(box.getImageUrl())
                .itemType("MYSTERY_BOX")
                .build();
    }

    // Gộp cả 2 loại vào 1 list items
    default List<OrderItemResponse> mapAllItems(Order order) {
        List<OrderItemResponse> result = new ArrayList<>();

        // Thêm sản phẩm thường
        if (order.getOrderDetails() != null) {
            order.getOrderDetails().stream()
                    .map(this::toItemResponse)
                    .filter(item -> item != null)
                    .forEach(result::add);
        }

        // Thêm túi mù
        if (order.getMysteryBoxes() != null) {
            order.getMysteryBoxes().stream()
                    .map(this::toMysteryBoxItemResponse)
                    .filter(item -> item != null)
                    .forEach(result::add);
        }

        return result;
    }
}