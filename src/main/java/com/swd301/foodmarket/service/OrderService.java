package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.OrderCreationRequest;
import com.swd301.foodmarket.dto.request.OrderUpdateRequest;
import com.swd301.foodmarket.dto.response.OrderResponse;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderCreationRequest request);
    List<OrderResponse> getAllOrders();
    OrderResponse updateOrder(Integer id, OrderUpdateRequest request);
    List<OrderResponse> getOrdersByUserId(Integer userId);
    void deleteOrder(Integer id);

    /**
     * ✅ Tính phí ship dựa vào khoảng cách shop → địa chỉ buyer
     * Dùng cho FE preview trước khi đặt hàng
     * @param shippingAddress địa chỉ buyer nhập
     * @param shopId          id của shop (để lấy địa chỉ shop)
     */
    BigDecimal calculateShippingFee(String shippingAddress, Integer shopId);
}