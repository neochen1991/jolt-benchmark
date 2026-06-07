package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {
    @Id
    private String eventId;
    private String paymentId;
    private String providerTransactionId;
    private String eventType;
    private BigDecimal amount;
    private String signature;
    @Lob
    private String rawPayload;
    private boolean processed;
    private Instant receivedAt;

    protected WebhookEvent() {
    }

    public WebhookEvent(String eventId, String paymentId, String providerTransactionId, String eventType,
            BigDecimal amount, String signature, String rawPayload, boolean processed) {
        this.eventId = eventId;
        this.paymentId = paymentId;
        this.providerTransactionId = providerTransactionId;
        this.eventType = eventType;
        this.amount = amount;
        this.signature = signature;
        this.rawPayload = rawPayload;
        this.processed = processed;
        this.receivedAt = Instant.now();
    }
}
