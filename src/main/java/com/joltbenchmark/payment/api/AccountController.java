package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.AdminBalanceAdjustmentRequest;
import com.joltbenchmark.payment.api.dto.AdminBalanceAdjustmentResponse;
import com.joltbenchmark.payment.api.dto.TransactionResponse;
import com.joltbenchmark.payment.repository.PaymentTransactionRepository;
import com.joltbenchmark.payment.service.AccountService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final PaymentTransactionRepository transactions;
    private final AccountService accounts;

    public AccountController(PaymentTransactionRepository transactions, AccountService accounts) {
        this.transactions = transactions;
        this.accounts = accounts;
    }

    @GetMapping("/{merchantId}/transactions")
    List<TransactionResponse> listTransactions(@PathVariable String merchantId) {
        return transactions.findByMerchantIdOrderByCreatedAtAsc(merchantId)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @PostMapping("/admin/adjustments")
    AdminBalanceAdjustmentResponse adjustBalance(@Valid @RequestBody AdminBalanceAdjustmentRequest request) {
        return accounts.adjustBalance(request.merchantId(), request.amount(), request.currency(), request.operator(), request.reason());
    }
}
