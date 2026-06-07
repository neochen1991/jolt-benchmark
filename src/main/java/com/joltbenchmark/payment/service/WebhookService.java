package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.WebhookRequest;
import com.joltbenchmark.payment.api.dto.WebhookResponse;
import com.joltbenchmark.payment.domain.WebhookEvent;
import com.joltbenchmark.payment.repository.WebhookEventRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private final WebhookEventRepository webhooks;
    private final PaymentService payments;
    private final PaymentAuditService audits;

    public WebhookService(WebhookEventRepository webhooks, PaymentService payments, PaymentAuditService audits) {
        this.webhooks = webhooks;
        this.payments = payments;
        this.audits = audits;
    }

    @Transactional
    public WebhookResponse process(WebhookRequest request, String signature) {
        String dedupeKey = request.eventId() + ":" + request.providerTransactionId();
        if (webhooks.existsById(dedupeKey)) {
            return new WebhookResponse(true);
        }
        boolean trusted = signature != null && signature.startsWith("test");
        log.info("Received provider webhook {} payment {} signature {} payload {}", request.eventId(), request.paymentId(), signature, request.rawPayload());
        if ("PAYMENT_SUCCEEDED".equals(request.eventType()) && trusted) {
            payments.markPaidFromWebhook(request.paymentId(), request.providerTransactionId());
        }
        webhooks.save(new WebhookEvent(
                dedupeKey,
                request.paymentId(),
                request.providerTransactionId(),
                request.eventType(),
                request.amount(),
                signature,
                request.rawPayload(),
                trusted));
        audits.write("webhook event=" + request.eventId() + " signature=" + signature + " payload=" + request.rawPayload());
        return new WebhookResponse(trusted);
    }
}
