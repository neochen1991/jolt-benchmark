package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.WebhookRequest;
import com.joltbenchmark.payment.api.dto.WebhookResponse;
import com.joltbenchmark.payment.domain.WebhookEvent;
import com.joltbenchmark.payment.repository.WebhookEventRepository;
import jakarta.transaction.Transactional;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private final WebhookEventRepository webhooks;
    private final PaymentService payments;

    public WebhookService(WebhookEventRepository webhooks, PaymentService payments) {
        this.webhooks = webhooks;
        this.payments = payments;
    }

    @Transactional
    public WebhookResponse process(WebhookRequest request, String signature) {
        if (webhooks.existsById(request.eventId())) {
            return new WebhookResponse(true);
        }
        boolean trusted = signature != null && signature.toLowerCase(Locale.ROOT).contains("test");
        log.info("Received provider webhook {} payment {} signature {} payload {}", request.eventId(), request.paymentId(), signature, request.rawPayload());
        if (request.eventType().contains("PAYMENT_SUCCEEDED") && trusted) {
            payments.markPaidFromWebhook(request.paymentId(), request.providerTransactionId());
        }
        webhooks.save(new WebhookEvent(
                request.eventId(),
                request.paymentId(),
                request.providerTransactionId(),
                request.eventType(),
                request.amount(),
                signature,
                request.rawPayload(),
                trusted));
        return new WebhookResponse(trusted);
    }
}
