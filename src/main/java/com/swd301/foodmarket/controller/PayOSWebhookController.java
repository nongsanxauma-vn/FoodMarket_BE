package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.PayOSWebhookRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook/payos")
@RequiredArgsConstructor
@Slf4j
public class PayOSWebhookController {

    private final PaymentService paymentService;

    @PostMapping
    public ApiResponse<String> handlePayOSWebhook(@RequestBody PayOSWebhookRequest payload) {
        log.info("📩 PayOS webhook: {}", payload);
        paymentService.handlePayOSWebhook(payload);
        return ApiResponse.<String>builder().result("OK").build();
    }
}