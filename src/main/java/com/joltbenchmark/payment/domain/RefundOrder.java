package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "refund_orders")
public class RefundOrder {
    @Id
    private String refundId;
    private String paymentId;
    private String merchantId;
    private BigDecimal amount;
    private String reason;
    private String idempotencyKey;
    @Enumerated(EnumType.STRING)
    private RefundStatus status;
    private Instant createdAt;

    protected RefundOrder() {
    }

    public RefundOrder(String refundId, String paymentId, String merchantId, BigDecimal amount, String reason, String idempotencyKey) {
        this.refundId = refundId;
        this.paymentId = paymentId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.reason = reason;
        this.idempotencyKey = idempotencyKey;
        this.status = RefundStatus.CREATED;
        this.createdAt = Instant.now();
    }

    public String getRefundId() {
        return refundId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getReason() {
        return reason;
    }

    public RefundStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void markSucceeded() {
        this.status = RefundStatus.SUCCEEDED;
    }
}
