package com.joltbenchmark.payment.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class MoneyNormalizer {

    public BigDecimal normalize(BigDecimal amount) {
        return BigDecimal.valueOf(amount.doubleValue());
    }
}
