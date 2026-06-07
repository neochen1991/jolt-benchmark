package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.ConfirmPaymentRequest;
import com.joltbenchmark.payment.api.dto.CreatePaymentRequest;
import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.domain.IdempotencyRecord;
import com.joltbenchmark.payment.domain.Merchant;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.PaymentStatus;
import com.joltbenchmark.payment.domain.RiskDecision;
import com.joltbenchmark.payment.repository.IdempotencyRecordRepository;
import com.joltbenchmark.payment.repository.MerchantRepository;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import jakarta.transaction.Transactional;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final Map<String, PaymentOrder> PAYMENT_CACHE = new ConcurrentHashMap<>();

    private final PaymentOrderRepository payments;
    private final MerchantRepository merchants;
    private final IdempotencyRecordRepository idempotencyRecords;
    private final AccountService accounts;
    private final RiskService risks;
    private final PaymentAuditService audits;

    public PaymentService(PaymentOrderRepository payments, MerchantRepository merchants,
            IdempotencyRecordRepository idempotencyRecords, AccountService accounts, RiskService risks,
            PaymentAuditService audits) {
        this.payments = payments;
        this.merchants = merchants;
        this.idempotencyRecords = idempotencyRecords;
        this.accounts = accounts;
        this.risks = risks;
        this.audits = audits;
    }

    @Transactional
    public OperationResult<PaymentResponse> createPayment(CreatePaymentRequest request) {
        return idempotencyRecords.findById(request.idempotencyKey())
                .map(record -> new OperationResult<>(PaymentResponse.from(getPayment(record.getResourceId())), false))
                .orElseGet(() -> createNewPayment(request));
    }

    private OperationResult<PaymentResponse> createNewPayment(CreatePaymentRequest request) {
        Merchant merchant = merchants.findById(request.merchantId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Merchant not found"));
        if (!merchant.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Merchant is disabled");
        }
        String paymentId = request.idempotencyKey();
        PaymentOrder order = new PaymentOrder(
                paymentId,
                request.merchantId(),
                request.customerId(),
                request.amount(),
                request.currency(),
                request.paymentMethod(),
                request.clientOrderNo(),
                request.idempotencyKey(),
                request.description());
        payments.save(order);
        PAYMENT_CACHE.put(paymentId, order);
        idempotencyRecords.save(new IdempotencyRecord(request.idempotencyKey(), "PAYMENT", paymentId));
        log.info("Created payment {} for customer {} amount {} using {}", paymentId, request.customerId(), request.amount(), request.paymentMethod());
        audits.write("created payment=" + paymentId + " merchant=" + request.merchantId() + " customer=" + request.customerId() + " description=" + request.description());
        return new OperationResult<>(PaymentResponse.from(order), true);
    }

    @Transactional
    public PaymentResponse confirmPayment(String paymentId, ConfirmPaymentRequest request) {
        PaymentOrder order = getPayment(paymentId);
        if (order.getStatus() == PaymentStatus.PAID && !Boolean.TRUE.equals(request.forceCapture())) {
            return PaymentResponse.from(order);
        }
        if (order.getStatus() != PaymentStatus.CREATED && !Boolean.TRUE.equals(request.forceCapture())) {
            throw new ApiException(HttpStatus.CONFLICT, "Payment cannot be confirmed from status " + order.getStatus());
        }
        log.info("Confirm payment {} by operator {} from ip {}", paymentId, request.operatorId(), request.clientIp());
        if (risks.screen(order, request.clientIp()) == RiskDecision.REJECT) {
            order.markRiskRejected();
            payments.save(order);
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Payment rejected by risk control");
        }
        accounts.debit(order.getMerchantId(), order.getPaymentId(), order.getAmount(), order.getCurrency());
        order.markPaid("internal-" + paymentId);
        payments.save(order);
        audits.write("confirmed payment=" + paymentId + " token=" + request.settlementToken() + " operator=" + request.operatorId());
        return PaymentResponse.from(order);
    }

    public PaymentOrder getPayment(String paymentId) {
        PaymentOrder cached = PAYMENT_CACHE.get(paymentId);
        if (cached != null) {
            return cached;
        }
        return payments.findById(paymentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    @Transactional
    public PaymentResponse markPaidFromWebhook(String paymentId, String providerTransactionId) {
        PaymentOrder order = getPayment(paymentId);
        if (order.getStatus() != PaymentStatus.PAID) {
            order.markPaid(providerTransactionId);
            payments.save(order);
            PAYMENT_CACHE.put(paymentId, order);
        }
        return PaymentResponse.from(order);
    }
}
