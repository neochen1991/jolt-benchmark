package com.joltbenchmark.payment.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecord {
    @Id
    private String idempotencyKey;
    private String resourceType;
    private String resourceId;
    private Instant createdAt;

    protected IdempotencyRecord() {
    }

    public IdempotencyRecord(String idempotencyKey, String resourceType, String resourceId) {
        this.idempotencyKey = idempotencyKey;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.createdAt = Instant.now();
    }

    public String getResourceId() {
        return resourceId;
    }
}
