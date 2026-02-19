package com.banking.account.service;

import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("1000.00");
    private static final Random RANDOM = new Random();

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Account createAccount(Long userId) {
        String accountNumber = generateAccountNumber();
        Account account = new Account();
        account.setUserId(userId);
        account.setAccountNumber(accountNumber);
        account.setBalance(INITIAL_BALANCE);
        account.setAccountType("SAVINGS");
        return accountRepository.save(account);
    }

    public List<Account> getAccountsByUserId(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    public Optional<Account> getByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public Optional<Account> getById(Long id) {
        return accountRepository.findById(id);
    }

    @Transactional
    public void updateBalance(Long accountId, BigDecimal newBalance) {
        accountRepository.findById(accountId).ifPresent(acc -> {
            acc.setBalance(newBalance);
            accountRepository.save(acc);
        });
    }

    @Transactional
    public Optional<Account> debit(Long accountId, BigDecimal amount) {
        return accountRepository.findById(accountId)
                .filter(acc -> acc.getBalance().compareTo(amount) >= 0)
                .map(acc -> {
                    acc.setBalance(acc.getBalance().subtract(amount));
                    return accountRepository.save(acc);
                });
    }

    @Transactional
    public Optional<Account> credit(Long accountId, BigDecimal amount) {
        return accountRepository.findById(accountId)
                .map(acc -> {
                    acc.setBalance(acc.getBalance().add(amount));
                    return accountRepository.save(acc);
                });
    }

    private String generateAccountNumber() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        String num = sb.toString();
        if (accountRepository.findByAccountNumber(num).isPresent()) {
            return generateAccountNumber();
        }
        return num;
    }
}
