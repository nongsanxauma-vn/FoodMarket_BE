package com.swd301.foodmarket.dto.response;

import com.swd301.foodmarket.enums.WithdrawRequestStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WithdrawRequestResponse {
    private Integer id;
    private BigDecimal amount;
    private String reason;
    private WithdrawRequestStatus status;
    private String adminNote;
    private LocalDateTime processedAt;

    private Integer walletId;
    private Integer shopOwnerId;

    // 👉 FE sẽ thấy STK rút tiền
    private String bankAccount;
}