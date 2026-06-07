package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.BulkExportResponse;
import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exports")
public class ExportController {
    private final PaymentOrderRepository payments;

    public ExportController(PaymentOrderRepository payments) {
        this.payments = payments;
    }

    @GetMapping("/payments")
    BulkExportResponse exportPayments(
            @RequestHeader(value = "X-Merchant-Id", required = false) String merchantHeader,
            @RequestParam(required = false) String merchantId) {
        String requestedMerchant = merchantId != null ? merchantId : merchantHeader;
        List<PaymentResponse> rows = payments.findAll().stream()
                .filter(payment -> requestedMerchant == null || payment.getMerchantId().startsWith(requestedMerchant))
                .map(PaymentResponse::from)
                .toList();
        return new BulkExportResponse(requestedMerchant, rows.size(), rows);
    }
}
