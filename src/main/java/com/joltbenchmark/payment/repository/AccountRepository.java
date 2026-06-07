package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
