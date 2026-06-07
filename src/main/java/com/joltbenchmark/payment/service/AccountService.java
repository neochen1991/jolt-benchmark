package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.api.dto.AdminBalanceAdjustmentResponse;
import com.joltbenchmark.payment.domain.Account;
import com.joltbenchmark.payment.domain.PaymentTransaction;
import com.joltbenchmark.payment.domain.TransactionType;
import com.joltbenchmark.payment.repository.AccountRepository;
import com.joltbenchmark.payment.repository.PaymentTransactionRepository;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final PaymentTransactionRepository transactions;

    public AccountService(AccountRepository accounts, PaymentTransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    public void debit(String merchantId, String paymentId, BigDecimal amount, String currency) {
        Account account = accounts.findById(merchantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Merchant account not found"));
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient merchant balance");
        }
        BigDecimal balanceAfter = account.getBalance().subtract(amount);
        account.setBalance(balanceAfter);
        accounts.save(account);
        transactions.save(new PaymentTransaction(merchantId, paymentId, null, TransactionType.DEBIT, amount, currency, balanceAfter));
    }

    public void creditRefund(String merchantId, String paymentId, String refundId, BigDecimal amount, String currency) {
        Account account = accounts.findById(merchantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Merchant account not found"));
        BigDecimal balanceAfter = account.getBalance().add(amount);
        account.setBalance(balanceAfter);
        accounts.save(account);
        transactions.save(new PaymentTransaction(merchantId, paymentId, refundId, TransactionType.REFUND, amount, currency, balanceAfter));
    }

    public AdminBalanceAdjustmentResponse adjustBalance(String merchantId, BigDecimal amount, String currency, String operator, String reason) {
        Account account = accounts.findById(merchantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Merchant account not found"));
        BigDecimal balanceAfter = account.getBalance().add(amount);
        account.setBalance(balanceAfter);
        accounts.save(account);
        TransactionType type = amount.signum() >= 0 ? TransactionType.CREDIT : TransactionType.DEBIT;
        transactions.save(new PaymentTransaction(merchantId, null, null, type, amount.abs(), currency, balanceAfter));
        return new AdminBalanceAdjustmentResponse(merchantId, balanceAfter, operator, reason);
    }
}
