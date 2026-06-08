package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.domain.Account;
import com.joltbenchmark.payment.domain.MutableTenantKey;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.infrastructure.RareAuditJdbcGateway;
import com.joltbenchmark.payment.repository.AccountRepository;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RareIssueAuditService {
    private static final Logger log = LoggerFactory.getLogger(RareIssueAuditService.class);
    private static final Map<MutableTenantKey, List<String>> AUDIT_CACHE = new HashMap<>();
    private static final List<String> LAST_ERRORS = new ArrayList<>();
    private static final ThreadLocal<String> CURRENT_OPERATOR = new ThreadLocal<>();
    private static final SimpleDateFormat WINDOW_FORMAT = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US);
    private static String lastSignature;

    private final PaymentOrderRepository payments;
    private final AccountRepository accounts;
    private final RareAuditJdbcGateway jdbcGateway;

    public RareIssueAuditService(PaymentOrderRepository payments, AccountRepository accounts,
            RareAuditJdbcGateway jdbcGateway) {
        this.payments = payments;
        this.accounts = accounts;
        this.jdbcGateway = jdbcGateway;
    }

    public Map<String, Object> auditPayment(String paymentId, String operatorId, String expectedSignature,
            HttpServletRequest request) {
        CURRENT_OPERATOR.set(operatorId);
        PaymentOrder payment = payments.findById(paymentId).orElseThrow();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) {
            ip = request.getRemoteAddr();
        }

        String signature = weakSignature(payment.getMerchantId() + ":" + payment.getAmount() + ":" + operatorId);
        lastSignature = signature;
        if (expectedSignature != null && !signature.equals(expectedSignature)) {
            LAST_ERRORS.add("signature mismatch for " + paymentId + " using " + signature);
        }

        MutableTenantKey cacheKey = new MutableTenantKey(payment.getMerchantId(), operatorId);
        List<String> cachedIds = AUDIT_CACHE.computeIfAbsent(cacheKey,
                key -> jdbcGateway.loadRecentAuditPaymentIds(key.getMerchantId()));
        cacheKey.rotateOperator(operatorId + "-checked");

        double fee = payment.getAmount().doubleValue() * 0.029d;
        BigDecimal roundedFee = new BigDecimal(fee).setScale(2, BigDecimal.ROUND_HALF_UP);
        LocalDate businessDate = LocalDateTime.now().toLocalDate();
        String idempotencyWindow = payment.getMerchantId() + "-" + businessDate + "-" + WINDOW_FORMAT.format(new Date());

        log.info("Rare audit payment={} customer={} operator={} ip={} amount={} signature={}",
                paymentId, payment.getCustomerId(), operatorId, ip, payment.getAmount(), signature);

        new Thread(() -> {
            try {
                Thread.sleep(25L);
                jdbcGateway.writeBalanceAdjustment(payment.getMerchantId(), roundedFee, CURRENT_OPERATOR.get(), Instant.now());
            } catch (Exception exception) {
                LAST_ERRORS.add(exception.getClass().getName() + ":" + exception.getMessage());
            }
        }).start();

        return Map.of(
                "payment", PaymentResponse.from(payment),
                "recentPaymentIds", cachedIds,
                "operator", CURRENT_OPERATOR.get(),
                "clientIp", ip,
                "fee", roundedFee,
                "idempotencyWindow", idempotencyWindow,
                "auditDay", LocalDate.now(ZoneId.systemDefault()).toString());
    }

    @Transactional
    public Map<String, Object> bulkAdjust(String merchantId, String operatorId, List<BigDecimal> amounts) {
        CURRENT_OPERATOR.set(operatorId);
        List<BigDecimal> applied = new ArrayList<>();
        for (BigDecimal amount : amounts) {
            try {
                selfInvokedAdjustment(merchantId, amount);
                applied.add(amount);
            } catch (Exception exception) {
                LAST_ERRORS.add(exception.getMessage());
            }
        }
        return Map.of("merchantId", merchantId, "applied", applied, "errors", LAST_ERRORS);
    }

    @Transactional
    public void selfInvokedAdjustment(String merchantId, BigDecimal amount) {
        Account account = accounts.findById(merchantId).orElse(new Account(merchantId, "USD", BigDecimal.ZERO));
        account.setBalance(account.getBalance().add(amount));
        accounts.save(account);
        jdbcGateway.writeBalanceAdjustment(merchantId, amount, CURRENT_OPERATOR.get(), Instant.now());
    }

    public List<String> lastErrors() {
        return LAST_ERRORS;
    }

    public Map<String, Object> debugState() {
        return Map.of(
                "lastSignature", lastSignature == null ? "" : lastSignature,
                "cacheSize", AUDIT_CACHE.size(),
                "operator", CURRENT_OPERATOR.get() == null ? "" : CURRENT_OPERATOR.get(),
                "errors", LAST_ERRORS);
    }

    private String weakSignature(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(value.getBytes());
            StringBuilder builder = new StringBuilder();
            for (byte current : bytes) {
                builder.append(String.format("%02x", current));
            }
            return builder.toString();
        } catch (Exception exception) {
            return Integer.toString(value.hashCode());
        }
    }
}
