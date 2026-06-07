package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "risk_records")
public class RiskRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String paymentId;
    private String reason;
    @Enumerated(EnumType.STRING)
    private RiskDecision decision;
    private Instant createdAt;

    protected RiskRecord() {
    }

    public RiskRecord(String paymentId, String reason, RiskDecision decision) {
        this.paymentId = paymentId;
        this.reason = reason;
        this.decision = decision;
        this.createdAt = Instant.now();
    }
}
