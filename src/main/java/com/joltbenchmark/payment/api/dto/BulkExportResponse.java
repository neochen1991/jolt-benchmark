package com.joltbenchmark.payment.api.dto;

import java.util.List;

public record BulkExportResponse(
        String requestedByMerchant,
        int count,
        List<PaymentResponse> payments) {
}
