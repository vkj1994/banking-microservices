package com.banking.account.config;

import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadAccounts(AccountRepository accountRepository) {
        return args -> {
            if (accountRepository.count() == 0) {
                Account a1 = new Account();
                a1.setUserId(1L);
                a1.setAccountNumber("1000000001");
                a1.setBalance(new BigDecimal("5000.00"));
                a1.setAccountType("SAVINGS");
                accountRepository.save(a1);

                Account a2 = new Account();
                a2.setUserId(1L);
                a2.setAccountNumber("1000000002");
                a2.setBalance(new BigDecimal("3000.00"));
                a2.setAccountType("SAVINGS");
                accountRepository.save(a2);

                Account a3 = new Account();
                a3.setUserId(2L);
                a3.setAccountNumber("1000000003");
                a3.setBalance(new BigDecimal("2500.00"));
                a3.setAccountType("SAVINGS");
                accountRepository.save(a3);
            }
        };
    }
}
