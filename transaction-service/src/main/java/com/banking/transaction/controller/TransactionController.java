package com.banking.transaction.controller;

import com.banking.transaction.dto.TransferRequest;
import com.banking.transaction.dto.TransferResponse;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest request) {
        try {
            Transaction tx = transactionService.transfer(request);
            return ResponseEntity.ok(new TransferResponse(tx.getId(), "Transfer successful", true));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new TransferResponse(null, e.getMessage(), false));
        }
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(@PathVariable Long accountId) {
        List<Transaction> transactions = transactionService.getLast20ByAccountId(accountId);
        return ResponseEntity.ok(transactions);
    }
}
