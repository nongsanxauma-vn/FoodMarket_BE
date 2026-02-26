package com.swd301.foodmarket.exception;


import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999,"Uncategorized Error", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_EXISTED(1001, "User already exists", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(1002, "Role not found", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1003, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1004, "Unauthorized", HttpStatus.FORBIDDEN),
    INVALID_KEY(1005, "Invalid key", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(10010, "User not existed",HttpStatus.NOT_FOUND),
//   Create user errors
    EMAIL_INVALID(1006, "Email invalid", HttpStatus.BAD_REQUEST),
    EMAIL_REQUIRED(1009, "Email required", HttpStatus.BAD_REQUEST),
    EMAIL_TOO_LONG(1011, "Email too long", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1007, "Password must be at least 8 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_REQUIRED(1008, "Password required", HttpStatus.BAD_REQUEST),
    PASSWORD_WRONG(1013, "Password wrong", HttpStatus.BAD_REQUEST),
    ROLE_REQUIRED(1012, "Role required", HttpStatus.BAD_REQUEST),
    PASSWORD_MISMATCH(1014, "The verification password does not match", HttpStatus.BAD_REQUEST),
    PASSWORD_SAME_AS_OLD(1015, "The new password must not be the same as the old password", HttpStatus.BAD_REQUEST),

    MYSTERY_BOX_NOT_FOUND(2001, "Mystery box not found", HttpStatus.NOT_FOUND),

    // Wallet errors
    WALLET_EXISTED(3001, "Wallet already exists for this shop owner", HttpStatus.BAD_REQUEST),
    WALLET_NOT_FOUND(3002, "Wallet not found for this shop owner", HttpStatus.NOT_FOUND),
    WITHDRAW_REQUEST_NOT_FOUND(3003, "Withdraw request not found", HttpStatus.NOT_FOUND),
    INSUFFICIENT_BALANCE(3004, "Insufficient balance in wallet", HttpStatus.BAD_REQUEST),
    BANK_ACCOUNT_NOT_FOUND(3005, "Bank account not found for this user", HttpStatus.BAD_REQUEST),
    WITHDRAW_REQUEST_ALREADY_PROCESSED(3006, "Withdraw request has already been processed", HttpStatus.BAD_REQUEST),
    INVALID_AMOUNT(3007, "Invalid amount for withdraw request", HttpStatus.BAD_REQUEST),
    PLATFORM_WALLET_NOT_FOUND(3008, "Platform wallet not found", HttpStatus.INTERNAL_SERVER_ERROR),
    PLATFORM_BALANCE_NOT_ENOUGH(3009, "Platform balance is not enough to approve this withdraw request", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_WITHDRAW_STATUS(3010, "Invalid withdraw request status for this operation", HttpStatus.BAD_REQUEST),
    PAYOS_CREATE_QR_FAILED(4001, "Failed to create PayOS QR code", HttpStatus.INTERNAL_SERVER_ERROR),
    WALLET_FROZEN_BALANCE_NOT_ENOUGH(3011, "Frozen balance in wallet is not enough to approve this withdraw request", HttpStatus.INTERNAL_SERVER_ERROR),

    ;

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
