package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.RefundOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundOrderRepository extends JpaRepository<RefundOrder, String> {
    Optional<RefundOrder> findByIdempotencyKey(String idempotencyKey);
}
