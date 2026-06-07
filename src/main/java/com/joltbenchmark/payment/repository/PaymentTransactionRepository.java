package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.PaymentTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByMerchantIdOrderByCreatedAtAsc(String merchantId);
}
