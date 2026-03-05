package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.ShipperLocationRequest;
import com.swd301.foodmarket.dto.response.ShipperLocationResponse;
import com.swd301.foodmarket.service.ShipperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ShipperWebSocketController {

    private final ShipperService shipperService;
    private final SimpMessagingTemplate messagingTemplate; // ✅ dùng cái này để broadcast dynamic topic

    /**
     * Shipper gửi vị trí GPS qua WebSocket
     *
     * Client SEND tới:      /app/shipper/location
     * Server broadcast tới: /topic/order/{orderId}/location
     *
     * Buyer/Admin subscribe /topic/order/{orderId}/location → nhận real-time
     */
    @MessageMapping("/shipper/location")
    public void updateLocation(@Valid ShipperLocationRequest request) {
        log.info("[WS] Shipper location update for order: {}, lat={}, lng={}",
                request.getOrderId(), request.getLatitude(), request.getLongitude());

        ShipperLocationResponse response = shipperService.updateLocation(request);

        // ✅ Broadcast đúng topic động theo orderId
        String destination = "/topic/order/" + request.getOrderId() + "/location";
        messagingTemplate.convertAndSend(destination, response);

        log.info("[WS] Broadcasted to {}", destination);
    }
}