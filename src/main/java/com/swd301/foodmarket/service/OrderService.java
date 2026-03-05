package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.OrderCreationRequest;
import com.swd301.foodmarket.dto.request.OrderUpdateRequest;
import com.swd301.foodmarket.dto.response.OrderResponse;
import com.swd301.foodmarket.entity.Order;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderCreationRequest request);
    List<OrderResponse> getAllOrders();
    OrderResponse updateOrder(Integer id, OrderUpdateRequest request);
    List<OrderResponse> getOrdersByUserId(Integer userId);
    void deleteOrder(Integer id);
}
