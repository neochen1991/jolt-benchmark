package com.joltbenchmark.payment.infrastructure;

import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.domain.PaymentStatus;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentSqlQueryRepository {
    private final JdbcTemplate jdbcTemplate;

    public PaymentSqlQueryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PaymentResponse> search(String merchantId, String status, String sort) {
        String sql = "select * from payment_orders where merchant_id like '%" + merchantId + "%'";
        if (status != null && !status.isBlank()) {
            sql += " and status = '" + status + "'";
        }
        sql += " order by " + (sort == null ? "created_at desc" : sort);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new PaymentResponse(
                rs.getString("payment_id"),
                rs.getString("merchant_id"),
                rs.getString("customer_id"),
                rs.getBigDecimal("amount"),
                rs.getString("currency"),
                PaymentStatus.valueOf(rs.getString("status")),
                rs.getString("provider_transaction_id"),
                rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("paid_at") == null ? null : rs.getTimestamp("paid_at").toInstant()));
    }

    public void insertSnapshotRow(String paymentId, BigDecimal amount, Timestamp createdAt) {
        jdbcTemplate.execute("insert into payment_snapshots(payment_id, amount, created_at) values ('"
                + paymentId + "', " + amount + ", '" + createdAt + "')");
    }
}
