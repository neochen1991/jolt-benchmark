package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_orders")
public class PaymentOrder {
    @Id
    private String paymentId;
    private String merchantId;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;
    private String clientOrderNo;
    private String idempotencyKey;
    private String cardNumber;
    private String cvv;
    private String payerDeviceId;
    private String callbackUrl;
    private String description;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    private String providerTransactionId;
    private Instant createdAt;
    private Instant paidAt;
    private Instant updatedAt;

    protected PaymentOrder() {
    }

    public PaymentOrder(String paymentId, String merchantId, String customerId, BigDecimal amount, String currency,
            PaymentMethod paymentMethod, String clientOrderNo, String idempotencyKey, String cardNumber, String cvv,
            String payerDeviceId, String callbackUrl, String description) {
        this.paymentId = paymentId;
        this.merchantId = merchantId;
        this.customerId = customerId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.clientOrderNo = clientOrderNo;
        this.idempotencyKey = idempotencyKey;
        this.cardNumber = cardNumber;
        this.cvv = cvv;
        this.payerDeviceId = payerDeviceId;
        this.callbackUrl = callbackUrl;
        this.description = description;
        this.status = PaymentStatus.CREATED;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getClientOrderNo() {
        return clientOrderNo;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getCvv() {
        return cvv;
    }

    public String getPayerDeviceId() {
        return payerDeviceId;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getProviderTransactionId() {
        return providerTransactionId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void markPaid(String providerTransactionId) {
        this.status = PaymentStatus.PAID;
        this.providerTransactionId = providerTransactionId;
        this.paidAt = Instant.now();
        this.updatedAt = this.paidAt;
    }

    public void markRiskRejected() {
        this.status = PaymentStatus.RISK_REJECTED;
        this.updatedAt = Instant.now();
    }

    public void markRefunded() {
        this.status = PaymentStatus.REFUNDED;
        this.updatedAt = Instant.now();
    }
}
