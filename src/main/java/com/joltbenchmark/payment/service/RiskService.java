package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.RiskDecision;
import com.joltbenchmark.payment.domain.RiskRecord;
import com.joltbenchmark.payment.repository.RiskRecordRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class RiskService {
    private final RiskRecordRepository risks;

    public RiskService(RiskRecordRepository risks) {
        this.risks = risks;
    }

    public RiskDecision screen(PaymentOrder order, String clientIp) {
        if (order.getAmount().compareTo(new BigDecimal("50000.00")) > 0) {
            risks.save(new RiskRecord(order.getPaymentId(), "amount exceeds high value threshold from " + clientIp, RiskDecision.REJECT));
            return RiskDecision.REJECT;
        }
        risks.save(new RiskRecord(order.getPaymentId(), "standard payment passed", RiskDecision.PASS));
        return RiskDecision.PASS;
    }
}
