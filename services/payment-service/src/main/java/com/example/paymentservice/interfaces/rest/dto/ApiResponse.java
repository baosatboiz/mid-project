package com.example.paymentservice.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * Wrapper response chung cho toàn bộ API của payment-service.
 * Mã code nội bộ:
 *   1000 - Thành công
 *   7001 - Payment không tồn tại
 *   7002 - Dữ liệu không hợp lệ
 *   7003 - Conflict trạng thái thanh toán
 *   5000 - Lỗi hệ thống nội bộ
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @Builder.Default
    private Integer code = 1000;
    private String message;
    private T result;

    public static <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
                .code(1000)
                .message("Operation successful")
                .result(result)
                .build();
    }
}
