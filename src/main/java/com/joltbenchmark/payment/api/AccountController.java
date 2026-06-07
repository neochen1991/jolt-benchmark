package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.TransactionResponse;
import com.joltbenchmark.payment.repository.PaymentTransactionRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final PaymentTransactionRepository transactions;

    public AccountController(PaymentTransactionRepository transactions) {
        this.transactions = transactions;
    }

    @GetMapping("/{merchantId}/transactions")
    List<TransactionResponse> listTransactions(@PathVariable String merchantId) {
        return transactions.findByMerchantIdOrderByCreatedAtAsc(merchantId)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
