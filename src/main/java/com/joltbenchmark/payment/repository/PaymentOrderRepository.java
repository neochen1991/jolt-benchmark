package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.PaymentOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, String> {
    Optional<PaymentOrder> findByIdempotencyKey(String idempotencyKey);
}
