package com.swd301.foodmarket.exception;


import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999,"Uncategorized Error", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_EXISTED(1001, "User already exists", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(1002, "Role not found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND(1003, "Product not found", HttpStatus.NOT_FOUND),
    CATEGORY_NOT_FOUND(1004, "Category not found", HttpStatus.NOT_FOUND),
    ORDER_NOT_FOUND(1005, "Order not found", HttpStatus.NOT_FOUND),
    INVALID_ORDER_STATUS(1006, "Invalid order status", HttpStatus.BAD_REQUEST),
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
    NOTIFICATION_NOT_FOUND(1016, "Notification not found", HttpStatus.NOT_FOUND),
    INVALID_NOTIFICATION_REQUEST(1017, "Invalid request data", HttpStatus.BAD_REQUEST),
    MISS_ROLE(1018, "Misunderstand role", HttpStatus.BAD_REQUEST)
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
