package com.swd301.foodmarket.mapper;
import com.swd301.foodmarket.dto.response.OrderItemResponse;
import com.swd301.foodmarket.dto.response.OrderResponse;
import com.swd301.foodmarket.entity.Order;
import com.swd301.foodmarket.entity.OrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "items", expression = "java(mapItems(order.getOrderDetails()))")
    OrderResponse toResponse(Order order);

    default OrderItemResponse toItemResponse(OrderDetail detail) {
        return OrderItemResponse.builder()
                .orderDetailId(detail.getId())
                .productId(detail.getProduct().getId())
                .productName(detail.getProduct().getProductName())
                .quantity(detail.getQuantity())
                .unitPrice(detail.getUnitPrice())
                .build();
    }

    default java.util.List<OrderItemResponse> mapItems(java.util.List<OrderDetail> details) {
        if (details == null) return java.util.Collections.emptyList();

        return details.stream()
                .map(this::toItemResponse)
                .toList();
    }
}
