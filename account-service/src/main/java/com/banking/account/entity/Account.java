package com.banking.account.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "account_number", unique = true, length = 10)
    private String accountNumber;

    @Column(precision = 15, scale = 2)
    private BigDecimal balance = new BigDecimal("1000.00");

    @Column(name = "account_type", length = 20)
    private String accountType = "SAVINGS";
}
