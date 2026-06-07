package com.joltbenchmark.payment.api.dto;

import com.joltbenchmark.payment.domain.PaymentTransaction;
import com.joltbenchmark.payment.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        String paymentId,
        String refundId,
        TransactionType type,
        BigDecimal amount,
        String currency,
        BigDecimal balanceAfter,
        Instant createdAt) {

    public static TransactionResponse from(PaymentTransaction transaction) {
        return new TransactionResponse(
                transaction.getPaymentId(),
                transaction.getRefundId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getBalanceAfter(),
                transaction.getCreatedAt());
    }
}
