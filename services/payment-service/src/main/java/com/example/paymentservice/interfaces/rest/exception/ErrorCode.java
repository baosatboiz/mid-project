package com.example.paymentservice.interfaces.rest.exception;

import com.example.paymentservice.application.exception.ApplicationError;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * Ánh xạ ApplicationError sang mã lỗi HTTP và mã nội bộ của payment-service.
 * Mã nội bộ theo payment-service.yaml:
 *   7001 - Payment không tồn tại
 *   7002 - Dữ liệu thanh toán không hợp lệ
 *   7003 - Conflict trạng thái thanh toán
 *   5000 - Lỗi hệ thống nội bộ
 */
@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(5000, "Lỗi hệ thống nội bộ", HttpStatus.INTERNAL_SERVER_ERROR),
    PAYMENT_NOT_FOUND(7001, "Payment không tồn tại", HttpStatus.NOT_FOUND),
    MISSING_REQUIRED_FIELD(7002, "Dữ liệu thanh toán không hợp lệ", HttpStatus.BAD_REQUEST),
    INVALID_PAYMENT_STATE(7003, "Conflict trạng thái thanh toán", HttpStatus.CONFLICT),
    CORRELATION_FAILED(5000, "Lỗi correlate kết quả về orchestration", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public static ErrorCode from(ApplicationError applicationError) {
        return switch (applicationError) {
            case PAYMENT_NOT_FOUND -> PAYMENT_NOT_FOUND;
            case MISSING_REQUIRED_FIELD -> MISSING_REQUIRED_FIELD;
            case INVALID_PAYMENT_STATE -> INVALID_PAYMENT_STATE;
            case CORRELATION_FAILED -> CORRELATION_FAILED;
        };
    }
}
