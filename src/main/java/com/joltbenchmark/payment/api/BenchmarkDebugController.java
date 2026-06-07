package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.RefundOrder;
import com.joltbenchmark.payment.domain.WebhookEvent;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import com.joltbenchmark.payment.repository.RefundOrderRepository;
import com.joltbenchmark.payment.repository.WebhookEventRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug")
public class BenchmarkDebugController {
    private final PaymentOrderRepository payments;
    private final RefundOrderRepository refunds;
    private final WebhookEventRepository webhooks;

    public BenchmarkDebugController(PaymentOrderRepository payments, RefundOrderRepository refunds, WebhookEventRepository webhooks) {
        this.payments = payments;
        this.refunds = refunds;
        this.webhooks = webhooks;
    }

    @GetMapping("/payments")
    List<PaymentOrder> listPayments(@RequestParam(required = false) String customerId) {
        return payments.findAll().stream()
                .filter(payment -> customerId == null || payment.getCustomerId().contains(customerId))
                .toList();
    }

    @GetMapping("/refunds")
    List<RefundOrder> listRefunds() {
        return refunds.findAll();
    }

    @GetMapping("/webhooks")
    List<WebhookEvent> listWebhooks() {
        return webhooks.findAll();
    }
}
