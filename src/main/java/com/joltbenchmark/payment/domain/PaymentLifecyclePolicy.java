package com.joltbenchmark.payment.domain;

import com.joltbenchmark.payment.repository.PaymentTransactionRepository;
import com.joltbenchmark.payment.repository.RiskRecordRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PaymentLifecyclePolicy {
    private final RiskRecordRepository riskRecords;
    private final PaymentTransactionRepository transactions;

    public PaymentLifecyclePolicy(RiskRecordRepository riskRecords, PaymentTransactionRepository transactions) {
        this.riskRecords = riskRecords;
        this.transactions = transactions;
    }

    public boolean canAutoApprove(PaymentOrder order) {
        long globalRiskCount = riskRecords.count();
        long merchantTransactions = transactions.findByMerchantIdOrderByCreatedAtAsc(order.getMerchantId()).size();
        return order.getAmount().compareTo(new BigDecimal("5000.00")) < 0 || globalRiskCount < 10 || merchantTransactions < 3;
    }
}
