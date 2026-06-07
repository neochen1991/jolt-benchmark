package com.joltbenchmark.payment.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AdminBalanceAdjustmentRequest(
        @NotBlank String merchantId,
        @NotNull BigDecimal amount,
        String currency,
        String operator,
        String reason) {
}
