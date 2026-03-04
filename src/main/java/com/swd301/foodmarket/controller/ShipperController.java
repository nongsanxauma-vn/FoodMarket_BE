package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.UpdateOrderStatusRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.dto.response.AvailableOrderResponse;
import com.swd301.foodmarket.dto.response.ShipperLocationResponse;
import com.swd301.foodmarket.dto.response.ShipperOrderResponse;
import com.swd301.foodmarket.service.ShipperService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shipper")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ShipperController {

    ShipperService shipperService;

    /**
     * Shipper xem danh sách đơn hàng đang chờ (chưa có shipper nhận)
     * GET /shipper/orders/available
     */
    @GetMapping("/orders/available")
    @PreAuthorize("hasRole('SHIPPER')")
    public ApiResponse<List<AvailableOrderResponse>> getAvailableOrders() {
        log.info("[SHIPPER] Get available orders");
        return ApiResponse.<List<AvailableOrderResponse>>builder()
                .result(shipperService.getAvailableOrders())
                .build();
    }

    /**
     * Shipper nhận đơn hàng
     * POST /shipper/orders/{orderId}/accept
     */
    @PostMapping("/orders/{orderId}/accept")
    @PreAuthorize("hasRole('SHIPPER')")
    public ApiResponse<ShipperOrderResponse> acceptOrder(@PathVariable Integer orderId) {
        log.info("[SHIPPER] Accept order: {}", orderId);
        return ApiResponse.<ShipperOrderResponse>builder()
                .result(shipperService.acceptOrder(orderId))
                .message("Order accepted successfully")
                .build();
    }

    /**
     * Shipper cập nhật trạng thái đơn hàng (DELIVERED / FAILED)
     * POST /shipper/orders/{orderId}/status
     */
    @PostMapping("/orders/{orderId}/status")
    @PreAuthorize("hasRole('SHIPPER')")
    public ApiResponse<ShipperOrderResponse> updateOrderStatus(
            @PathVariable Integer orderId,
            @RequestBody @Valid UpdateOrderStatusRequest request
    ) {
        log.info("[SHIPPER] Update order {} status to {}", orderId, request.getStatus());
        return ApiResponse.<ShipperOrderResponse>builder()
                .result(shipperService.updateOrderStatus(orderId, request))
                .build();
    }

    /**
     * Shipper xem danh sách đơn của mình
     * GET /shipper/orders/my
     */
    @GetMapping("/orders/my")
    @PreAuthorize("hasRole('SHIPPER')")
    public ApiResponse<List<ShipperOrderResponse>> getMyOrders() {
        log.info("[SHIPPER] Get my orders");
        return ApiResponse.<List<ShipperOrderResponse>>builder()
                .result(shipperService.getMyOrders())
                .build();
    }

    /**
     * Buyer/Admin lấy vị trí hiện tại của shipper đang giao đơn (REST fallback)
     * GET /shipper/location/order/{orderId}
     *
     * Dùng khi không có WebSocket (vd: mobile polling mỗi 10 giây)
     */
    @GetMapping("/location/order/{orderId}")
    @PreAuthorize("hasAnyRole('BUYER', 'ADMIN', 'SHIPPER')")
    public ApiResponse<ShipperLocationResponse> getShipperLocation(@PathVariable Integer orderId) {
        log.info("[TRACKING] Get shipper location for order: {}", orderId);
        return ApiResponse.<ShipperLocationResponse>builder()
                .result(shipperService.getShipperLocationByOrder(orderId))
                .build();
    }
}