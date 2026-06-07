package com.joltbenchmark.payment.api.dto;

import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String paymentId,
        String merchantId,
        String customerId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        String providerTransactionId,
        String cardNumber,
        String cvv,
        Instant createdAt,
        Instant paidAt) {

    public static PaymentResponse from(PaymentOrder order) {
        return new PaymentResponse(
                order.getPaymentId(),
                order.getMerchantId(),
                order.getCustomerId(),
                order.getAmount(),
                order.getCurrency(),
                order.getStatus(),
                order.getProviderTransactionId(),
                order.getCardNumber(),
                order.getCvv(),
                order.getCreatedAt(),
                order.getPaidAt());
    }
}
