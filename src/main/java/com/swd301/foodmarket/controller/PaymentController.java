package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.CreatePaymentRequest;
import com.swd301.foodmarket.dto.response.PaymentResponse;
import com.swd301.foodmarket.service.PaymentService;
import com.swd301.foodmarket.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ApiResponse<PaymentResponse> createPayment(@RequestBody @Valid CreatePaymentRequest request) {
        return ApiResponse.<PaymentResponse>builder()
                .result(paymentService.createPayment(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PaymentResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<PaymentResponse>builder()
                .result(paymentService.getById(id))
                .build();
    }

    @PutMapping("/{id}/status")
    public ApiResponse<PaymentResponse> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status
    ) {
        return ApiResponse.<PaymentResponse>builder()
                .result(paymentService.updateStatus(id, status))
                .build();
    }

    @PostMapping("/payos")
    public ApiResponse<PaymentResponse> createPaymentPayOS(
            @Valid @RequestBody CreatePaymentRequest request
    ) {
        return ApiResponse.<PaymentResponse>builder()
                .result(paymentService.createPaymentWithPayOS(request))
                .build();
    }
}