package com.joltbenchmark.payment.api.dto;

import com.joltbenchmark.payment.domain.RefundOrder;
import com.joltbenchmark.payment.domain.RefundStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record RefundResponse(
        String refundId,
        String paymentId,
        BigDecimal amount,
        RefundStatus status,
        String reason,
        Instant createdAt) {

    public static RefundResponse from(RefundOrder refund) {
        return new RefundResponse(
                refund.getRefundId(),
                refund.getPaymentId(),
                refund.getAmount(),
                refund.getStatus(),
                refund.getReason(),
                refund.getCreatedAt());
    }
}
