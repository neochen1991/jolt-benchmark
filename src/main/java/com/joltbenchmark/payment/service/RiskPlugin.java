package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.domain.PaymentOrder;

public interface RiskPlugin {
    boolean reject(PaymentOrder order);
}
