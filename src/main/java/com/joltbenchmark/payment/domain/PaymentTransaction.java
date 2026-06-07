package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String merchantId;
    private String paymentId;
    private String refundId;
    @Enumerated(EnumType.STRING)
    private TransactionType type;
    private BigDecimal amount;
    private String currency;
    private BigDecimal balanceAfter;
    private Instant createdAt;

    protected PaymentTransaction() {
    }

    public PaymentTransaction(String merchantId, String paymentId, String refundId, TransactionType type,
            BigDecimal amount, String currency, BigDecimal balanceAfter) {
        this.merchantId = merchantId;
        this.paymentId = paymentId;
        this.refundId = refundId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.balanceAfter = balanceAfter;
        this.createdAt = Instant.now();
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getRefundId() {
        return refundId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
