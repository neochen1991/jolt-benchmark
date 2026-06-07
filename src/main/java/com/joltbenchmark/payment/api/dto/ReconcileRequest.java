package com.joltbenchmark.payment.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ReconcileRequest(
        @NotBlank String merchantId,
        @NotBlank String rawCsv,
        String operator) {
}
