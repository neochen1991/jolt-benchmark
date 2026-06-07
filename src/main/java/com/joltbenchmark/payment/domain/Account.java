package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private String merchantId;
    private String currency;
    private BigDecimal balance;
    private Instant updatedAt;

    protected Account() {
    }

    public Account(String merchantId, String currency, BigDecimal balance) {
        this.merchantId = merchantId;
        this.currency = currency;
        this.balance = balance;
        this.updatedAt = Instant.now();
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
        this.updatedAt = Instant.now();
    }
}
