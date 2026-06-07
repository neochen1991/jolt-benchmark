package com.joltbenchmark.payment.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmPaymentRequest(
        @NotBlank String operatorId,
        @NotBlank String clientIp,
        Boolean skipRiskCheck,
        String overrideReason) {
}
