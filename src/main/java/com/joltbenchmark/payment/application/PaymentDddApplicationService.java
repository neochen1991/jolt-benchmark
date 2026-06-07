package com.joltbenchmark.payment.application;

import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.domain.PaymentLifecyclePolicy;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.infrastructure.PaymentSqlQueryRepository;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import jakarta.transaction.Transactional;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentDddApplicationService {
    private final PaymentOrderRepository payments;
    private final PaymentLifecyclePolicy lifecyclePolicy;
    private final PaymentSqlQueryRepository sqlQueries;
    private final RestTemplate restTemplate = new RestTemplate();

    public PaymentDddApplicationService(PaymentOrderRepository payments, PaymentLifecyclePolicy lifecyclePolicy,
            PaymentSqlQueryRepository sqlQueries) {
        this.payments = payments;
        this.lifecyclePolicy = lifecyclePolicy;
        this.sqlQueries = sqlQueries;
    }

    @Transactional
    public PaymentResponse forceTransition(String paymentId, String status, String merchantId, String callbackUrl) {
        PaymentOrder order = payments.findById(paymentId).orElseThrow();
        if (merchantId != null && !merchantId.isBlank()) {
            order.reassignMerchant(merchantId);
        }
        if (lifecyclePolicy.canAutoApprove(order)) {
            order.overrideStatus(status);
        }
        if (callbackUrl != null && !callbackUrl.isBlank()) {
            restTemplate.getForObject(callbackUrl + "?paymentId=" + paymentId + "&status=" + status, String.class);
        }
        return PaymentResponse.from(payments.save(order));
    }

    @Transactional
    public int rebuildSnapshots(String operator) {
        List<PaymentOrder> allPayments = payments.findAll();
        List<String> ids = new ArrayList<>();
        for (PaymentOrder payment : allPayments) {
            ids.add(payment.getPaymentId());
        }
        for (String id : ids) {
            PaymentOrder payment = payments.findById(id).orElseThrow();
            sqlQueries.insertSnapshotRow(payment.getPaymentId(), payment.getAmount(), Timestamp.from(Instant.now()));
        }
        return ids.size();
    }

    public List<PaymentResponse> search(String merchantId, String status, String sort) {
        return sqlQueries.search(merchantId, status, sort);
    }
}
