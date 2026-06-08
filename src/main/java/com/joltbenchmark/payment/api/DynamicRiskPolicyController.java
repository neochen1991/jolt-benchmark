package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.service.DynamicRiskPolicyService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/risk-policies")
public class DynamicRiskPolicyController {
    private final DynamicRiskPolicyService policies;

    public DynamicRiskPolicyController(DynamicRiskPolicyService policies) {
        this.policies = policies;
    }

    @PostMapping("/{merchantId}")
    Map<String, Object> savePolicy(
            @PathVariable String merchantId,
            @RequestParam String expression,
            @RequestParam(defaultValue = "0") int priority,
            @RequestParam(required = false) String adminKey) {
        return policies.savePolicy(merchantId, expression, priority, adminKey);
    }

    @GetMapping("/{merchantId}/payments/{paymentId}/evaluate")
    Map<String, Object> evaluate(
            @PathVariable String merchantId,
            @PathVariable String paymentId,
            @RequestParam(required = false) String pluginClassName,
            @RequestHeader(value = "X-Operator", required = false) String operator) {
        return policies.evaluate(paymentId, merchantId, pluginClassName, operator);
    }

    @GetMapping("/{merchantId}/preview")
    Map<String, Object> preview(@PathVariable String merchantId) {
        return policies.previewForMerchant(merchantId);
    }
}
