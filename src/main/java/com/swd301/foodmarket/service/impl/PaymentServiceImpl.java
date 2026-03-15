package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.CreatePaymentRequest;
import com.swd301.foodmarket.dto.request.PayOSCreateRequest;
import com.swd301.foodmarket.dto.request.PayOSWebhookRequest;
import com.swd301.foodmarket.dto.response.PayOSCreateResponse;
import com.swd301.foodmarket.dto.response.PaymentResponse;
import com.swd301.foodmarket.entity.*;
import com.swd301.foodmarket.enums.OrderStatus;
import com.swd301.foodmarket.enums.PaymentStatus;
import com.swd301.foodmarket.enums.TransactionStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.PaymentMapper;
import com.swd301.foodmarket.repository.OrderRepository;
import com.swd301.foodmarket.repository.PaymentRepository;
import com.swd301.foodmarket.repository.TransactionRepository;
import com.swd301.foodmarket.repository.WalletRepository;
import com.swd301.foodmarket.service.PaymentService;
import com.swd301.foodmarket.service.PayosService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentMapper paymentMapper;
    private final PayosService payosService;
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    @Override
    public PaymentResponse createPayment(CreatePaymentRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        String gateway = request.getPaymentGateway();
        if (gateway == null) gateway = request.getMethod();
        if (gateway == null) gateway = order.getPaymentMethod();
        if (gateway == null) gateway = "PAYOS"; // Default

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentGateway(gateway)
                .status(PaymentStatus.PENDING)
                .paymentDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse getById(Integer id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));
        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse updateStatus(Integer id, String status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        payment.setStatus(PaymentStatus.valueOf(status));
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        return paymentMapper.toResponse(payment);
    }

    @Transactional
    public PaymentResponse createPaymentWithPayOS(CreatePaymentRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getStatus().name().equals("PENDING")) {
            throw new AppException(ErrorCode.ORDER_NOT_PAYABLE);
        }

        BigDecimal amount = order.getTotalAmount();  // 🔥 LẤY TỪ ORDER

        String gateway = request.getPaymentGateway();
        if (gateway == null) gateway = request.getMethod();
        if (gateway == null) gateway = "PAYOS";

        Payment payment = paymentMapper.toEntity(request);
        payment.setOrder(order);
        payment.setAmount(amount);
        payment.setPaymentGateway(gateway);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        PayosPayoutResult qr = payosService.createQr(
                amount,
                payment.getId(),   // dùng paymentId làm orderCode cho PayOS
                null, null, null
        );

        if (!qr.isSuccess()) {
            throw new AppException(ErrorCode.PAYOS_CREATE_QR_FAILED);
        }

        payment.setPayosOrderCode(qr.getOrderCode());
        payment.setCheckoutUrl(qr.getCheckoutUrl());
        payment.setQrCodeUrl(qr.getQrCodeUrl());
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        return paymentMapper.toResponse(payment);
    }

    @Transactional
    public void handlePayOSWebhook(PayOSWebhookRequest payload) {

        if (payload == null || payload.getData() == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        String orderCode = payload.getData().getOrderCode();
        String status = payload.getData().getStatus();

        Payment payment = paymentRepository.findByPayosOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        // tránh webhook chạy nhiều lần
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        if ("PAID".equalsIgnoreCase(status)) {

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());

            Order order = payment.getOrder();
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);

            // ===== LẤY SHOP TỪ ORDER =====
            User shop = order.getShopOwner();

            Wallet wallet = walletRepository.findByShopOwner_Id(shop.getId())
                    .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

            BigDecimal amount = BigDecimal.valueOf(payload.getData().getAmount());

            // ===== CỘNG TIỀN =====
            // tiền vào frozen
            wallet.setFrozenBalance(wallet.getFrozenBalance().add(amount));

            // tổng doanh thu tăng
            wallet.setTotalRevenueAllTime(wallet.getTotalRevenueAllTime().add(amount));

            wallet.setUpdatedAt(LocalDateTime.now());

            walletRepository.save(wallet);

            // ===== CREATE TRANSACTION =====
            Transaction transaction = Transaction.builder()
                    .payment(payment)
                    .paymentGateway(payment.getPaymentGateway())
                    .amount(amount)
                    .balanceAfter(wallet.getFrozenBalance())
                    .status(TransactionStatus.SUCCESS)
                    .content("Thanh toán đơn hàng #" + order.getId())
                    .build();

            transactionRepository.save(transaction);
        }


        paymentRepository.save(payment);
    }
}
