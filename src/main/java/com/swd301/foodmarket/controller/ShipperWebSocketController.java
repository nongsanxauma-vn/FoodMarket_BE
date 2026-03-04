package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.ShipperLocationRequest;
import com.swd301.foodmarket.dto.response.ShipperLocationResponse;
import com.swd301.foodmarket.service.ShipperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ShipperWebSocketController {

    ShipperService shipperService;

    /**
     * Shipper gửi vị trí GPS qua WebSocket
     *
     * Client SEND tới: /app/shipper/location
     * Server broadcast tới: /topic/order/{orderId}/location
     *
     * Tất cả ai đang subscribe /topic/order/{orderId}/location
     * (buyer, admin) sẽ nhận được vị trí real-time
     */
    @MessageMapping("/shipper/location")
    @SendTo("/topic/order/{request.orderId}/location")
    public ShipperLocationResponse updateLocation(@Valid ShipperLocationRequest request) {
        log.info("[WS] Shipper location update for order: {}", request.getOrderId());
        return shipperService.updateLocation(request);
    }
}