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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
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
    public PaymentResponse getByIdOrOrderCode(String idOrOrderCode) {
        Payment payment;
        try {
            Integer id = Integer.parseInt(idOrOrderCode);
            payment = paymentRepository.findById(id)
                    .orElse(null);
        } catch (NumberFormatException e) {
            payment = null;
        }

        if (payment == null) {
            payment = paymentRepository.findByPayosOrderCode(idOrOrderCode)
                    .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));
        }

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

        BigDecimal amount = order.getTotalAmount();

        String gateway = request.getPaymentGateway();
        if (gateway == null) gateway = request.getMethod();
        if (gateway == null) gateway = "PAYOS";

        // 🔥 TẠO PAYMENT TRƯỚC
        Payment payment = paymentMapper.toEntity(request);
        payment.setOrder(order);
        payment.setAmount(amount);
        payment.setPaymentGateway(gateway);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        Integer paymentId = payment.getId();

        // 🔥 tạo orderCode unique để tránh trùng PayOS
        long orderCode = System.currentTimeMillis() + paymentId;

        PayosPayoutResult qr = payosService.createOrderPaymentQr(
                amount,
                orderCode,
                order.getId(),
                order.getBuyer().getFullName()
        );

        if (!qr.isSuccess()) {
            throw new AppException(ErrorCode.PAYOS_CREATE_QR_FAILED);
        }

        // 🔥 update lại payment
        payment.setPayosOrderCode(String.valueOf(orderCode));
        payment.setCheckoutUrl(qr.getCheckoutUrl());
        payment.setQrCodeUrl(qr.getQrCodeUrl());
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.save(payment);

        return paymentMapper.toResponse(payment);
    }

    @Transactional
    public void handlePayOSWebhook(PayOSWebhookRequest payload) {

        log.info("===== PAYOS WEBHOOK RECEIVED =====");
        log.info("Payload: {}", payload);

        if (payload == null || payload.getData() == null) {
            log.error("Invalid webhook payload");
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        String orderCode = payload.getData().getOrderCode();
        String status = payload.getData().getStatus();
        Long amountRaw = payload.getData().getAmount();

        log.info("OrderCode: {}", orderCode);
        log.info("Status: {}", status);
        log.info("Amount: {}", amountRaw);

        Payment payment = paymentRepository.findByOrderCodeForUpdate(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        log.info("Payment found with id: {}", payment.getId());

        // tránh webhook chạy nhiều lần
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            log.warn("Webhook already processed for orderCode {}", orderCode);
            return;
        }

        if ("PAID".equalsIgnoreCase(status)) {

            log.info("Payment status PAID detected");

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setUpdatedAt(LocalDateTime.now());

            Order order = payment.getOrder();

            log.info("Order found: {}", order.getId());

            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);

            // ===== LẤY SHOP =====
            User shop = order.getShopOwner();

            log.info("Shop owner id: {}", shop.getId());

            Wallet wallet = walletRepository.findByShopOwnerIdForUpdate(shop.getId())
                    .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

            log.info("Wallet found with id: {}", wallet.getId());
            log.info("Wallet frozen balance BEFORE: {}", wallet.getFrozenBalance());

            BigDecimal amount = BigDecimal.valueOf(amountRaw);

            // ===== CỘNG TIỀN =====
            wallet.setFrozenBalance(wallet.getFrozenBalance().add(amount));

            wallet.setTotalRevenueAllTime(
                    wallet.getTotalRevenueAllTime().add(amount)
            );

            wallet.setUpdatedAt(LocalDateTime.now());

            walletRepository.save(wallet);

            log.info("Wallet frozen balance AFTER: {}", wallet.getFrozenBalance());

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

            log.info("Transaction created successfully for order {}", order.getId());
        } else {

            log.warn("Webhook received but status is not PAID: {}", status);
        }

        paymentRepository.save(payment);

        log.info("===== PAYOS WEBHOOK PROCESS COMPLETED =====");
    }
    @Transactional
    public void confirmPaymentByOrderCode(String orderCode) {
        Payment payment = paymentRepository.findByOrderCodeForUpdate(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        Order order = payment.getOrder();

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        User shop = order.getShopOwner();

        Wallet wallet = walletRepository.findByShopOwnerIdForUpdate(shop.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

        BigDecimal amount = payment.getAmount();

        wallet.setFrozenBalance(wallet.getFrozenBalance().add(amount));

        wallet.setTotalRevenueAllTime(
                wallet.getTotalRevenueAllTime().add(amount)
        );

        wallet.setUpdatedAt(LocalDateTime.now());

        walletRepository.save(wallet);

        Transaction transaction = Transaction.builder()
                .payment(payment)
                .paymentGateway(payment.getPaymentGateway())
                .amount(amount)
                .balanceAfter(wallet.getFrozenBalance())
                .status(TransactionStatus.SUCCESS)
                .content("Thanh toán đơn hàng #" + order.getId())
                .build();

        transactionRepository.save(transaction);

        paymentRepository.save(payment);
    }



}
