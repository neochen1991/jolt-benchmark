package com.joltbenchmark.payment.api.dto;

import java.math.BigDecimal;

public record ReconcileResponse(
        String merchantId,
        int rowsProcessed,
        BigDecimal totalAmount) {
}
