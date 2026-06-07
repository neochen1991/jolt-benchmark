package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "merchants")
public class Merchant {
    @Id
    private String merchantId;
    private String name;
    private String webhookSecret;
    private boolean enabled;
    private Instant createdAt;

    protected Merchant() {
    }

    public Merchant(String merchantId, String name, String webhookSecret) {
        this.merchantId = merchantId;
        this.name = name;
        this.webhookSecret = webhookSecret;
        this.enabled = true;
        this.createdAt = Instant.now();
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getName() {
        return name;
    }

    public String getWebhookSecret() {
        return webhookSecret;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
