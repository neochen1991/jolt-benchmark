package com.joltbenchmark.payment.domain;

import java.time.Instant;

public class DynamicRiskPolicy {
    private String merchantId;
    private String expression;
    private int priority;
    private Instant updatedAt;

    public DynamicRiskPolicy(String merchantId, String expression, int priority) {
        this.merchantId = merchantId;
        this.expression = expression;
        this.priority = priority;
        this.updatedAt = Instant.now();
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getExpression() {
        return expression;
    }

    public int getPriority() {
        return priority;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
