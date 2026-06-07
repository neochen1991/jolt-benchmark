package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepository extends JpaRepository<Merchant, String> {
}
