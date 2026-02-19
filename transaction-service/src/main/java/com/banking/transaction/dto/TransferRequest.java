package com.banking.transaction.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    private Long fromAccountId;
    private Long toAccountId;
    private String toAccountNumber;
    private BigDecimal amount;
}
