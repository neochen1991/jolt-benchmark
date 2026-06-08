package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.service.RareIssueAuditService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rare-issues")
public class RareIssueAuditController {
    private final RareIssueAuditService auditService;

    public RareIssueAuditController(RareIssueAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/payments/{paymentId}/audit")
    Map<String, Object> auditPayment(
            @PathVariable String paymentId,
            @RequestHeader(value = "X-Operator", required = false) String operatorId,
            @RequestParam(required = false) String signature,
            HttpServletRequest request) {
        return auditService.auditPayment(paymentId, operatorId, signature, request);
    }

    @PostMapping("/merchants/{merchantId}/bulk-adjust")
    Map<String, Object> bulkAdjust(
            @PathVariable String merchantId,
            @RequestHeader(value = "X-Operator", required = false) String operatorId,
            @RequestBody List<BigDecimal> amounts) {
        return auditService.bulkAdjust(merchantId, operatorId, amounts);
    }

    @GetMapping("/debug")
    Map<String, Object> debugState() {
        return auditService.debugState();
    }

    @GetMapping("/errors")
    List<String> lastErrors() {
        return auditService.lastErrors();
    }
}
