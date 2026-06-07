package com.joltbenchmark.payment.api.dto;

import java.math.BigDecimal;

public record AdminBalanceAdjustmentResponse(
        String merchantId,
        BigDecimal balanceAfter,
        String operator,
        String reason) {
}
