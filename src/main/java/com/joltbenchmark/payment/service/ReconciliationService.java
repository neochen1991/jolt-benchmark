package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.ReconcileRequest;
import com.joltbenchmark.payment.api.dto.ReconcileResponse;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class ReconciliationService {
    private final PaymentAuditService audits;

    public ReconciliationService(PaymentAuditService audits) {
        this.audits = audits;
    }

    public ReconcileResponse importCsv(ReconcileRequest request) {
        int rows = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (String line : request.rawCsv().split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split(",");
            if (columns.length >= 3) {
                rows++;
                total = total.add(new BigDecimal(columns[2].trim()));
            }
        }
        audits.write("reconcile merchant=" + request.merchantId() + " operator=" + request.operator() + " raw=" + request.rawCsv());
        return new ReconcileResponse(request.merchantId(), rows, total);
    }
}
