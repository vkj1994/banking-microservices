package com.banking.transaction.service;

import com.banking.transaction.client.AccountServiceClient;
import com.banking.transaction.dto.TransferRequest;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;

    public TransactionService(TransactionRepository transactionRepository,
                               AccountServiceClient accountServiceClient) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
    }

    @Transactional
    public Transaction transfer(TransferRequest request) {
        if (request.getFromAccountId() == null || request.getAmount() == null) {
            throw new RuntimeException("Invalid transfer request");
        }
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        Long toAccountId = request.getToAccountId();
        if (toAccountId == null && request.getToAccountNumber() != null && !request.getToAccountNumber().isBlank()) {
            AccountServiceClient.AccountDto toByNumber = accountServiceClient.getAccountByNumber(request.getToAccountNumber().trim());
            if (toByNumber == null) throw new RuntimeException("To account number not found");
            toAccountId = toByNumber.getId();
        }
        if (toAccountId == null) {
            throw new RuntimeException("To account is required");
        }
        if (request.getFromAccountId().equals(toAccountId)) {
            throw new RuntimeException("From and to accounts cannot be same");
        }

        AccountServiceClient.AccountDto fromAccount = accountServiceClient.getAccount(request.getFromAccountId());
        if (fromAccount == null) {
            throw new RuntimeException("From account not found");
        }
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        AccountServiceClient.AccountDto toAccount = accountServiceClient.getAccount(toAccountId);
        if (toAccount == null) {
            throw new RuntimeException("To account not found");
        }

        accountServiceClient.debit(request.getFromAccountId(), request.getAmount());
        accountServiceClient.credit(toAccountId, request.getAmount());

        Transaction tx = new Transaction();
        tx.setFromAccountId(request.getFromAccountId());
        tx.setToAccountId(toAccountId);
        tx.setAmount(request.getAmount());
        tx.setTransactionType("TRANSFER");
        return transactionRepository.save(tx);
    }

    public List<Transaction> getLast20ByAccountId(Long accountId) {
        return transactionRepository.findLast20ByAccountId(accountId, PageRequest.of(0, 20));
    }
}
