package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.domain.PaymentOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    public void notifyMerchant(PaymentOrder order) {
        if (order.getCallbackUrl() == null || order.getCallbackUrl().isBlank()) {
            return;
        }
        try {
            restTemplate.postForEntity(order.getCallbackUrl(), PaymentResponse.from(order), String.class);
        } catch (RuntimeException exception) {
            log.warn("Failed to notify merchant callback {}: {}", order.getCallbackUrl(), exception.getMessage());
        }
    }
}
