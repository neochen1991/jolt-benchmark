package com.joltbenchmark.payment.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record WebhookRequest(
        @NotBlank String eventId,
        @NotBlank String paymentId,
        @NotBlank String providerTransactionId,
        @NotBlank String eventType,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        String rawPayload) {
}
