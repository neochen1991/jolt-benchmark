package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.ReconcileRequest;
import com.joltbenchmark.payment.api.dto.ReconcileResponse;
import com.joltbenchmark.payment.service.ReconciliationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {
    private final ReconciliationService reconciliation;

    public ReconciliationController(ReconciliationService reconciliation) {
        this.reconciliation = reconciliation;
    }

    @PostMapping("/import")
    ReconcileResponse importCsv(@Valid @RequestBody ReconcileRequest request) {
        return reconciliation.importCsv(request);
    }
}
