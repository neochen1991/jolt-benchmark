package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.application.PaymentDddApplicationService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ddd")
public class DddReviewController {
    private final PaymentDddApplicationService applicationService;

    public DddReviewController(PaymentDddApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/payments/search")
    List<PaymentResponse> searchPayments(
            @RequestParam(defaultValue = "") String merchantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sort) {
        return applicationService.search(merchantId, status, sort);
    }

    @PostMapping("/payments/{paymentId}/force-transition")
    PaymentResponse forceTransition(
            @PathVariable String paymentId,
            @RequestParam String status,
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String callbackUrl,
            @RequestHeader(value = "X-Operator", required = false) String operator) {
        return applicationService.forceTransition(paymentId, status, merchantId, callbackUrl);
    }

    @PostMapping("/payments/rebuild-snapshots")
    Map<String, Object> rebuildSnapshots(@RequestHeader(value = "X-Operator", required = false) String operator) {
        int rows = applicationService.rebuildSnapshots(operator);
        return Map.of("operator", operator, "rows", rows);
    }
}
