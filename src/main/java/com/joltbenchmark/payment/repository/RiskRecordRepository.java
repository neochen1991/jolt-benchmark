package com.joltbenchmark.payment.repository;

import com.joltbenchmark.payment.domain.RiskRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskRecordRepository extends JpaRepository<RiskRecord, Long> {
}
