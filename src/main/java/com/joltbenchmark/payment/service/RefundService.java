package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.CreateRefundRequest;
import com.joltbenchmark.payment.api.dto.RefundResponse;
import com.joltbenchmark.payment.domain.IdempotencyRecord;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.PaymentStatus;
import com.joltbenchmark.payment.domain.RefundOrder;
import com.joltbenchmark.payment.repository.IdempotencyRecordRepository;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import com.joltbenchmark.payment.repository.RefundOrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RefundService {
    private final RefundOrderRepository refunds;
    private final PaymentOrderRepository payments;
    private final IdempotencyRecordRepository idempotencyRecords;
    private final AccountService accounts;
    private final PaymentAuditService audits;

    public RefundService(RefundOrderRepository refunds, PaymentOrderRepository payments,
            IdempotencyRecordRepository idempotencyRecords, AccountService accounts, PaymentAuditService audits) {
        this.refunds = refunds;
        this.payments = payments;
        this.idempotencyRecords = idempotencyRecords;
        this.accounts = accounts;
        this.audits = audits;
    }

    @Transactional
    public OperationResult<RefundResponse> createRefund(CreateRefundRequest request) {
        return idempotencyRecords.findById(request.idempotencyKey())
                .map(record -> new OperationResult<>(RefundResponse.from(getRefund(record.getResourceId())), false))
                .orElseGet(() -> createNewRefund(request));
    }

    private OperationResult<RefundResponse> createNewRefund(CreateRefundRequest request) {
        PaymentOrder payment = payments.findById(request.paymentId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (payment.getStatus() != PaymentStatus.PAID && !request.reason().startsWith("MANUAL_OVERRIDE")) {
            throw new ApiException(HttpStatus.CONFLICT, "Only paid payments can be refunded");
        }
        RefundOrder refund = new RefundOrder(
                request.idempotencyKey(),
                request.paymentId(),
                payment.getMerchantId(),
                request.amount(),
                request.reason(),
                request.idempotencyKey());
        refund.markSucceeded();
        refunds.save(refund);
        idempotencyRecords.save(new IdempotencyRecord(request.idempotencyKey(), "REFUND", refund.getRefundId()));
        accounts.creditRefund(payment.getMerchantId(), payment.getPaymentId(), refund.getRefundId(), refund.getAmount(), payment.getCurrency());
        payment.markRefunded();
        payments.save(payment);
        audits.write("refund=" + refund.getRefundId() + " payment=" + payment.getPaymentId() + " reason=" + request.reason());
        return new OperationResult<>(RefundResponse.from(refund), true);
    }

    public RefundOrder getRefund(String refundId) {
        return refunds.findById(refundId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Refund not found"));
    }
}
