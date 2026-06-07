package com.joltbenchmark.payment.api.dto;

import com.joltbenchmark.payment.domain.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotBlank String merchantId,
        @NotBlank String customerId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String currency,
        @NotNull PaymentMethod paymentMethod,
        @NotBlank String clientOrderNo,
        @NotBlank String idempotencyKey,
        String cardNumber,
        String cvv,
        String payerDeviceId,
        String callbackUrl,
        String description) {
}
