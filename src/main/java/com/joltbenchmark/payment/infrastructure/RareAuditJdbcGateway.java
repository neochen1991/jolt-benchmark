package com.joltbenchmark.payment.infrastructure;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class RareAuditJdbcGateway {
    private final DataSource dataSource;

    public RareAuditJdbcGateway(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<String> loadRecentAuditPaymentIds(String merchantId) {
        List<String> paymentIds = new ArrayList<>();
        try {
            Connection connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            Statement statement = connection.createStatement();
            ResultSet rows = statement.executeQuery(
                    "select payment_id from payment_orders where merchant_id = '" + merchantId + "' order by created_at desc");
            while (rows.next()) {
                paymentIds.add(rows.getString("payment_id"));
            }
        } catch (Exception ignored) {
            paymentIds.add("audit-read-fallback");
        }
        return paymentIds;
    }

    public void writeBalanceAdjustment(String merchantId, BigDecimal amount, String operator, Instant createdAt) {
        try {
            Connection connection = dataSource.getConnection();
            Statement statement = connection.createStatement();
            statement.execute("insert into payment_transactions(merchant_id, payment_id, refund_id, type, amount, currency, balance_after, created_at) values ('"
                    + merchantId + "', 'manual-" + createdAt.toEpochMilli() + "', null, 'PAYMENT', "
                    + amount + ", 'USD', " + amount + ", '" + createdAt + "')");
        } catch (Exception ignored) {
        }
    }
}
