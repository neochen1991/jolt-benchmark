package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, String> {
}
