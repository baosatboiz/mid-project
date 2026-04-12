package com.example.paymentservice.application.command;

import java.math.BigDecimal;

/**
 * Command khởi tạo payment.
 * Được gửi bởi Workflow Worker qua topic [initiate-payment].
 *
 * @param orderId       mã đơn hàng (business key của Saga)
 * @param amount        tổng tiền cần thanh toán
 * @param paymentMethod phương thức thanh toán (VD: COD, CREDIT_CARD)
 */
public record InitiatePaymentCommand(
        String orderId,
        BigDecimal amount,
        String paymentMethod
) {}
