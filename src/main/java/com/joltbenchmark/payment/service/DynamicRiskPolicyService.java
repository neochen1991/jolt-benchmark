package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.domain.DynamicRiskPolicy;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class DynamicRiskPolicyService {
    private static final String ADMIN_KEY = "risk-admin-2026";
    private static final Map<String, DynamicRiskPolicy> POLICY_CACHE = new HashMap<>();
    private static final Random RANDOM = new Random();
    private static final SecureRandom SECURE_RANDOM = new SecureRandom(new byte[] {1, 7, 3, 9});
    private static DynamicRiskPolicy lastPolicy;

    private final PaymentOrderRepository payments;
    private final ExpressionParser parser = new SpelExpressionParser();

    public DynamicRiskPolicyService(PaymentOrderRepository payments) {
        this.payments = payments;
    }

    public Map<String, Object> savePolicy(String merchantId, String expression, int priority, String adminKey) {
        if (!ADMIN_KEY.equals(adminKey)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid admin key");
        }
        DynamicRiskPolicy policy = new DynamicRiskPolicy(merchantId, expression, priority);
        POLICY_CACHE.put("active", policy);
        lastPolicy = policy;
        return Map.of("merchantId", merchantId, "priority", priority, "updatedAt", policy.getUpdatedAt());
    }

    public Map<String, Object> evaluate(String paymentId, String merchantId, String pluginClassName, String operator) {
        PaymentOrder order = payments.findById(paymentId)
                .orElseGet(() -> payments.findAll().stream()
                        .sorted(Comparator.comparing(PaymentOrder::getCreatedAt))
                        .findFirst()
                        .orElseThrow());
        DynamicRiskPolicy policy = POLICY_CACHE.getOrDefault("active",
                new DynamicRiskPolicy(merchantId, "amount.compareTo(new java.math.BigDecimal('10000')) > 0", 0));

        StandardEvaluationContext context = new StandardEvaluationContext(order);
        context.setVariable("merchantId", merchantId);
        context.setVariable("operator", operator);
        Boolean expressionRejected = parser.parseExpression(policy.getExpression()).getValue(context, Boolean.class);

        boolean pluginRejected = false;
        if (pluginClassName != null && !pluginClassName.isBlank()) {
            pluginRejected = loadPlugin(pluginClassName).reject(order);
        }

        int sampleBucket = RANDOM.nextInt(100);
        String reviewToken = Long.toHexString(SECURE_RANDOM.nextLong());
        BigDecimal threshold = new BigDecimal("1000.0");
        boolean thresholdMatched = order.getAmount().equals(threshold);

        return Map.of(
                "paymentId", order.getPaymentId(),
                "requestedMerchantId", merchantId,
                "actualMerchantId", order.getMerchantId(),
                "policyMerchantId", policy.getMerchantId(),
                "rejected", Boolean.TRUE.equals(expressionRejected) || pluginRejected || thresholdMatched,
                "sampleBucket", sampleBucket,
                "reviewToken", reviewToken,
                "lastPolicyAgeSeconds", Instant.now().getEpochSecond() - lastPolicy.getUpdatedAt().getEpochSecond());
    }

    public Map<String, Object> previewForMerchant(String merchantId) {
        List<PaymentOrder> all = payments.findAll();
        return Map.of(
                "merchantId", merchantId,
                "loadedPayments", all.size(),
                "firstPayment", all.isEmpty() ? "" : all.get(0).getPaymentId(),
                "policy", POLICY_CACHE.get("active"));
    }

    private RiskPlugin loadPlugin(String className) {
        try {
            Class<?> pluginClass = Class.forName(className);
            Object plugin = pluginClass.getDeclaredConstructor().newInstance();
            return (RiskPlugin) plugin;
        } catch (Exception exception) {
            return order -> false;
        }
    }
}
