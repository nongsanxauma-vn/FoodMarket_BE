package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.WalletCreationRequest;
import com.swd301.foodmarket.dto.request.WithdrawRequestCreationRequest;
import com.swd301.foodmarket.dto.response.WalletResponse;
import com.swd301.foodmarket.dto.response.WithdrawRequestResponse;
import com.swd301.foodmarket.entity.PayosPayoutResult;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.entity.Wallet;
import com.swd301.foodmarket.entity.WithdrawRequest;
import com.swd301.foodmarket.enums.PayoutStatus;
import com.swd301.foodmarket.enums.WalletType;
import com.swd301.foodmarket.enums.WithdrawRequestStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.WalletMapper;
import com.swd301.foodmarket.mapper.WithdrawRequestMapper;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.repository.WalletRepository;
import com.swd301.foodmarket.repository.WithdrawRequestRepository;
import com.swd301.foodmarket.service.PayosService;
import com.swd301.foodmarket.service.WalletService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final WithdrawRequestRepository withdrawRequestRepository;
    private final WalletMapper walletMapper;
    private final WithdrawRequestMapper withdrawRequestMapper;
    private final UserRepository userRepository;
    private final PayosService payosService;
    private static final BigDecimal WITHDRAW_FEE_PERCENT = new BigDecimal("0.02"); // 2%

    @Override
    public WalletResponse getMyWallet() {
        User currentUser = getCurrentUser();

        Wallet wallet = walletRepository.findByShopOwner_Id(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

        return walletMapper.toResponse(wallet);
    }

    @Override
    @Transactional
    public WithdrawRequestResponse createWithdrawQr(Integer id) {

        WithdrawRequest wr = withdrawRequestRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.WITHDRAW_REQUEST_NOT_FOUND));

        // Chỉ cho tạo QR khi PENDING
        if (wr.getStatus() != WithdrawRequestStatus.PENDING) {
            throw new AppException(ErrorCode.INVALID_WITHDRAW_STATUS);
        }

        if (wr.getReceiveAmount() == null || wr.getReceiveAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_AMOUNT);
        }

        PayosPayoutResult qrResult = payosService.createQr(
                wr.getReceiveAmount(),
                wr.getId(),
                wr.getBankName(),
                wr.getBankAccountNumber(),
                wr.getBankAccountHolder()
        );

        if (qrResult == null ||
                (qrResult.getCheckoutUrl() == null && qrResult.getQrCodeUrl() == null)) {
            throw new AppException(ErrorCode.PAYOS_CREATE_QR_FAILED);
        }

        // ❗ CHỈ LƯU THÔNG TIN QR – KHÔNG ĐỔI STATUS, KHÔNG PAYOUT_AT
        wr.setPayoutProvider("PAYOS");
        wr.setPayoutStatus(PayoutStatus.CREATED);
        wr.setPayoutOrderCode(qrResult.getOrderCode());     // nên tách orderCode riêng
        wr.setPayoutQrUrl(qrResult.getQrCodeUrl());           // nếu bạn lưu trong DB
        wr.setPayoutCheckoutUrl(qrResult.getCheckoutUrl());       // nếu bạn lưu trong DB

        withdrawRequestRepository.save(wr);

        WithdrawRequestResponse res = withdrawRequestMapper.toResponse(wr);
        res.setQrCodeUrl(qrResult.getQrCodeUrl());
        res.setCheckoutUrl(qrResult.getCheckoutUrl());

        return res;
    }
    @Override
    @Transactional
    public WithdrawRequestResponse confirmWithdrawSuccess(Integer requestId, String adminNote) {

        User admin = getCurrentUser();

        WithdrawRequest wr = withdrawRequestRepository.findById(requestId)
                .orElseThrow(() -> new AppException(ErrorCode.WITHDRAW_REQUEST_NOT_FOUND));

        if (wr.getPayoutStatus() != PayoutStatus.CREATED) {
            throw new AppException(ErrorCode.INVALID_WITHDRAW_STATUS);
        }

        Wallet shopWallet = wr.getWallet();
        Wallet platformWallet = walletRepository.findByType(WalletType.PLATFORM)
                .orElseThrow(() -> new AppException(ErrorCode.PLATFORM_WALLET_NOT_FOUND));

        BigDecimal amount = wr.getAmount();

        // Validate an toàn
        if (shopWallet.getFrozenBalance().compareTo(amount) < 0) {
            throw new AppException(ErrorCode.WALLET_FROZEN_BALANCE_NOT_ENOUGH);
        }

        if (platformWallet.getTotalBalance().compareTo(wr.getReceiveAmount()) < 0) {
            throw new AppException(ErrorCode.PLATFORM_BALANCE_NOT_ENOUGH);
        }

        // Trừ ví
        shopWallet.setFrozenBalance(shopWallet.getFrozenBalance().subtract(amount));
        shopWallet.setTotalWithdrawn(shopWallet.getTotalWithdrawn().add(amount));

        platformWallet.setTotalBalance(
                platformWallet.getTotalBalance().subtract(wr.getReceiveAmount())
        );
        platformWallet.setCommissionWallet(
                platformWallet.getCommissionWallet().add(wr.getFee())
        );

        // Update trạng thái
        wr.setAdmin(admin);
        wr.setStatus(WithdrawRequestStatus.SUCCESS);
        wr.setAdminNote(adminNote);
        wr.setProcessedAt(LocalDateTime.now());
        wr.setPayoutStatus(PayoutStatus.SUCCESS);
        wr.setPayoutAt(LocalDateTime.now());

        walletRepository.save(shopWallet);
        walletRepository.save(platformWallet);
        withdrawRequestRepository.save(wr);

        return withdrawRequestMapper.toResponse(wr);
    }
    @Override
    public WithdrawRequestResponse createWithdrawRequest(WithdrawRequestCreationRequest request) {

        User shopOwner = getCurrentUser();

        Wallet wallet = walletRepository.findByShopOwner(shopOwner)
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_AMOUNT);
        }

        if (wallet.getTotalBalance().compareTo(request.getAmount()) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_BALANCE);
        }

        String bankName = request.getBankName();
        String bankAccountNumber = request.getBankAccountNumber();
        String bankAccountHolder = request.getBankAccountHolder();

        // Nếu FE không truyền → lấy từ hồ sơ shop owner
        if (bankName == null || bankName.isBlank()) {
            bankName = shopOwner.getBankName();
        }

        if (bankAccountNumber == null || bankAccountNumber.isBlank()) {
            bankAccountNumber = shopOwner.getBankAccount();
        }

        if (bankAccountHolder == null || bankAccountHolder.isBlank()) {
            bankAccountHolder = shopOwner.getBankAccountHolder();
        }

        if (bankName == null || bankAccountNumber == null || bankAccountHolder == null) {
            throw new AppException(ErrorCode.BANK_ACCOUNT_NOT_FOUND);
        }

        BigDecimal fee = request.getAmount().multiply(new BigDecimal("0.02")); // ví dụ phí 2%
        BigDecimal receiveAmount = request.getAmount().subtract(fee);

        WithdrawRequest wr = WithdrawRequest.builder()
                .wallet(wallet)
                .amount(request.getAmount())
                .fee(fee)
                .receiveAmount(receiveAmount)
                .reason(request.getReason())
                .status(WithdrawRequestStatus.PENDING)
                .bankName(request.getBankName())
                .bankAccountNumber(bankAccountNumber)
                .bankAccountHolder(request.getBankAccountHolder())
                .payoutProvider("PAYOS")
                .payoutStatus(PayoutStatus.PENDING)
                .build();

        withdrawRequestRepository.save(wr);

        wallet.setTotalBalance(wallet.getTotalBalance().subtract(request.getAmount()));
        wallet.setFrozenBalance(wallet.getFrozenBalance().add(request.getAmount()));
        walletRepository.save(wallet);

        return withdrawRequestMapper.toResponse(wr);
    }

    @Override
    @Transactional
    public WithdrawRequestResponse approveWithdraw(Integer requestId, String adminNote) {

        User admin = getCurrentUser();

        WithdrawRequest wr = withdrawRequestRepository.findById(requestId)
                .orElseThrow(() -> new AppException(ErrorCode.WITHDRAW_REQUEST_NOT_FOUND));

        if (wr.getStatus() != WithdrawRequestStatus.PENDING) {
            throw new AppException(ErrorCode.WITHDRAW_REQUEST_ALREADY_PROCESSED);
        }

        // 1️⃣ đánh dấu đang xử lý để tránh bấm 2 lần
        wr.setStatus(WithdrawRequestStatus.PROCESSING);
        wr.setAdmin(admin);
        wr.setAdminNote(adminNote);

        Wallet shopWallet = wr.getWallet();
        Wallet platformWallet = walletRepository.findByType(WalletType.PLATFORM)
                .orElseThrow(() -> new AppException(ErrorCode.PLATFORM_WALLET_NOT_FOUND));

        BigDecimal amount = wr.getAmount();

        BigDecimal fee = amount.multiply(WITHDRAW_FEE_PERCENT)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal receiveAmount = amount.subtract(fee)
                .setScale(2, RoundingMode.HALF_UP);

        if (platformWallet.getTotalBalance().compareTo(receiveAmount) < 0) {
            throw new AppException(ErrorCode.PLATFORM_BALANCE_NOT_ENOUGH);
        }

        PayosPayoutResult payoutResult = payosService.payout(
                wr.getBankAccountNumber(),
                wr.getBankName(),
                wr.getBankAccountHolder(),
                receiveAmount
        );

        if (!payoutResult.isSuccess()) {
            // ❌ Fail → rollback tiền frozen
            shopWallet.setFrozenBalance(shopWallet.getFrozenBalance().subtract(amount));
            shopWallet.setTotalBalance(shopWallet.getTotalBalance().add(amount));

            wr.setStatus(WithdrawRequestStatus.FAILED);
            wr.setPayoutStatus(PayoutStatus.FAILED);
            wr.setPayoutMessage(payoutResult.getMessage());
            wr.setProcessedAt(LocalDateTime.now());

            return withdrawRequestMapper.toResponse(wr);
        }

        // ✅ Thành công
        shopWallet.setFrozenBalance(shopWallet.getFrozenBalance().subtract(amount));
        shopWallet.setTotalWithdrawn(shopWallet.getTotalWithdrawn().add(amount));

        platformWallet.setTotalBalance(platformWallet.getTotalBalance().subtract(receiveAmount));
        platformWallet.setCommissionWallet(platformWallet.getCommissionWallet().add(fee));

        wr.setStatus(WithdrawRequestStatus.SUCCESS);
        wr.setFee(fee);
        wr.setReceiveAmount(receiveAmount);
        wr.setProcessedAt(LocalDateTime.now());
        wr.setPayoutStatus(PayoutStatus.SUCCESS);
        wr.setPayoutTransactionId(payoutResult.getTransactionId());
        wr.setPayoutAt(LocalDateTime.now());

        return withdrawRequestMapper.toResponse(wr);
    }

    @Override
    public WithdrawRequestResponse rejectWithdraw(Integer requestId, String adminNote) {
        User admin = getCurrentUser();

        WithdrawRequest wr = withdrawRequestRepository.findById(requestId)
                .orElseThrow(() -> new AppException(ErrorCode.WITHDRAW_REQUEST_NOT_FOUND));

        if (wr.getStatus() != WithdrawRequestStatus.PENDING) {
            throw new AppException(ErrorCode.WITHDRAW_REQUEST_ALREADY_PROCESSED);
        }
        wr.setAdmin(admin);
        wr.setStatus(WithdrawRequestStatus.REJECTED);
        wr.setAdminNote(adminNote);
        wr.setProcessedAt(LocalDateTime.now());

        Wallet wallet = wr.getWallet();
        wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(wr.getAmount()));
        wallet.setTotalBalance(wallet.getTotalBalance().add(wr.getAmount())); // trả tiền lại

        return withdrawRequestMapper.toResponse(wr);
    }

    @Override
    public List<WithdrawRequestResponse> getPendingWithdrawRequests() {
        return withdrawRequestMapper.toResponses(
                withdrawRequestRepository.findByStatus(WithdrawRequestStatus.PENDING)
        );
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String email = auth.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    @Override
    public List<WithdrawRequestResponse> getMyWithdrawRequests() {
        User shopOwner = getCurrentUser();

        Wallet wallet = walletRepository.findByShopOwner(shopOwner)
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

        return withdrawRequestMapper.toResponses(
                withdrawRequestRepository.findByWallet_ShopOwner_IdOrderByIdDesc(shopOwner.getId())
        );
    }

    @Override
    public List<WithdrawRequestResponse> getAllWithdrawRequests() {
        User admin = getCurrentUser();

        // nếu muốn chặt hơn có thể check role ADMIN ở đây
        return withdrawRequestMapper.toResponses(
                withdrawRequestRepository.findAllByOrderByIdDesc()
        );
    }
}