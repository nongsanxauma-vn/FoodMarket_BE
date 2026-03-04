package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.ShipperLocationRequest;
import com.swd301.foodmarket.dto.request.UpdateOrderStatusRequest;
import com.swd301.foodmarket.dto.response.AvailableOrderResponse;
import com.swd301.foodmarket.dto.response.ShipperLocationResponse;
import com.swd301.foodmarket.dto.response.ShipperOrderResponse;

import java.util.List;

public interface ShipperService {
    // REST: Xem danh sách đơn có thể nhận
    List<AvailableOrderResponse> getAvailableOrders();

    // REST: Nhận đơn hàng
    ShipperOrderResponse acceptOrder(Integer orderId);

    // REST: Cập nhật trạng thái đơn (SHIPPING, DELIVERED, FAILED)
    ShipperOrderResponse updateOrderStatus(Integer orderId, UpdateOrderStatusRequest request);

    // REST: Xem đơn của mình
    List<ShipperOrderResponse> getMyOrders();

    // WebSocket: Cập nhật vị trí GPS (gọi từ WebSocket controller)
    ShipperLocationResponse updateLocation(ShipperLocationRequest request);

    // REST fallback: Lấy vị trí hiện tại của shipper đang giao đơn
    ShipperLocationResponse getShipperLocationByOrder(Integer orderId);
}