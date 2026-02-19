package com.banking.transaction.config;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadTransactions(TransactionRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(createTx(1L, 2L, new BigDecimal("200.00"), 5));
                repo.save(createTx(2L, 1L, new BigDecimal("100.00"), 4));
                repo.save(createTx(1L, 3L, new BigDecimal("500.00"), 3));
                repo.save(createTx(3L, 1L, new BigDecimal("50.00"), 2));
                repo.save(createTx(2L, 3L, new BigDecimal("250.00"), 1));
            }
        };
    }

    private Transaction createTx(Long from, Long to, BigDecimal amount, int daysAgo) {
        Transaction t = new Transaction();
        t.setFromAccountId(from);
        t.setToAccountId(to);
        t.setAmount(amount);
        t.setTransactionType("TRANSFER");
        t.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return t;
    }
}
