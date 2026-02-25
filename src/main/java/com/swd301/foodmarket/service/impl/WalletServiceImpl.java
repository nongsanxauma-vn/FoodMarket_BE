package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.WalletCreationRequest;
import com.swd301.foodmarket.dto.request.WithdrawRequestCreationRequest;
import com.swd301.foodmarket.dto.response.WalletResponse;
import com.swd301.foodmarket.dto.response.WithdrawRequestResponse;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.entity.Wallet;
import com.swd301.foodmarket.entity.WithdrawRequest;
import com.swd301.foodmarket.enums.WithdrawRequestStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.WalletMapper;
import com.swd301.foodmarket.mapper.WithdrawRequestMapper;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.repository.WalletRepository;
import com.swd301.foodmarket.repository.WithdrawRequestRepository;
import com.swd301.foodmarket.service.WalletService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.Value;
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
public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final WithdrawRequestRepository withdrawRequestRepository;
    private final WalletMapper walletMapper;
    private final WithdrawRequestMapper withdrawRequestMapper;
    private final UserRepository userRepository;

    private static final BigDecimal WITHDRAW_FEE_PERCENT = new BigDecimal("0.02"); // 2%

    @Override
    public WalletResponse getMyWallet() {
        User currentUser = getCurrentUser();

        Wallet wallet = walletRepository.findByShopOwner_Id(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

        return walletMapper.toResponse(wallet);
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

        String bankAccount = request.getBankAccount();
        if (bankAccount == null || bankAccount.isBlank()) {
            bankAccount = shopOwner.getBankAccount();
        }

        if (bankAccount == null || bankAccount.isBlank()) {
            throw new AppException(ErrorCode.BANK_ACCOUNT_NOT_FOUND);
        }

        WithdrawRequest wr = WithdrawRequest.builder()
                .wallet(wallet)
                .amount(request.getAmount())
                .reason(request.getReason())
                .status(WithdrawRequestStatus.PENDING)
                .build();

        withdrawRequestRepository.save(wr);

        wallet.setTotalBalance(wallet.getTotalBalance().subtract(request.getAmount()));
        wallet.setFrozenBalance(wallet.getFrozenBalance().add(request.getAmount()));
        walletRepository.save(wallet);

        WithdrawRequestResponse response = withdrawRequestMapper.toResponse(wr);
        response.setBankAccount(bankAccount);

        return response;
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

        Wallet wallet = wr.getWallet();

        BigDecimal amount = wr.getAmount();

        // ✅ Tính phí rút tiền (ví dụ 2%)
        BigDecimal fee = amount.multiply(WITHDRAW_FEE_PERCENT)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal receiveAmount = amount.subtract(fee)
                .setScale(2, RoundingMode.HALF_UP);

        // ✅ Gắn admin xử lý
        wr.setAdmin(admin);
        wr.setStatus(WithdrawRequestStatus.APPROVED);
        wr.setAdminNote(adminNote);
        wr.setProcessedAt(LocalDateTime.now());

        // ✅ Cập nhật ví shop
        wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(amount));
        wallet.setTotalWithdrawn(wallet.getTotalWithdrawn().add(amount));

        // ✅ Cộng phí vào ví hệ thống (commissionWallet)
        wallet.setCommissionWallet(
                wallet.getCommissionWallet().add(fee)
        );

        withdrawRequestRepository.save(wr);

        WithdrawRequestResponse response = withdrawRequestMapper.toResponse(wr);

        return response;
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
}