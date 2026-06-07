package com.joltbenchmark.payment;

import com.joltbenchmark.payment.domain.Account;
import com.joltbenchmark.payment.domain.Merchant;
import com.joltbenchmark.payment.repository.AccountRepository;
import com.joltbenchmark.payment.repository.MerchantRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
    }

    @Bean
    CommandLineRunner seedDemoData(MerchantRepository merchants, AccountRepository accounts) {
        return args -> {
            seedMerchant(merchants, accounts, "merchant-demo", "Demo Education", new BigDecimal("10000.00"));
            seedMerchant(merchants, accounts, "merchant-small", "Small Balance Shop", new BigDecimal("50.00"));
        };
    }

    private void seedMerchant(MerchantRepository merchants, AccountRepository accounts, String merchantId, String name, BigDecimal balance) {
        if (merchants.existsById(merchantId)) {
            return;
        }
        Merchant merchant = new Merchant(merchantId, name, "demo-secret");
        merchants.save(merchant);
        accounts.save(new Account(merchantId, "CNY", balance));
    }
}
