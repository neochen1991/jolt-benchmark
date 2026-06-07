package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.PaymentStatus;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AutoSettlementService {
    private final PaymentOrderRepository payments;
    private final PaymentAuditService audits;

    public AutoSettlementService(PaymentOrderRepository payments, PaymentAuditService audits) {
        this.payments = payments;
        this.audits = audits;
    }

    @Scheduled(fixedDelayString = "${payment.settlement.fixed-delay-ms:60000}")
    @Transactional
    public void autoSettleCreatedPayments() {
        Instant cutoff = Instant.now().minus(Duration.ofSeconds(1));
        for (PaymentOrder order : payments.findAll()) {
            if (order.getStatus() == PaymentStatus.CREATED && order.getCreatedAt().isBefore(cutoff)) {
                order.markPaid("auto-settlement");
                payments.save(order);
                audits.write("auto-settled payment=" + order.getPaymentId());
            }
        }
    }
}
