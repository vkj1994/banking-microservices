package com.banking.transaction.client;

import com.banking.transaction.entity.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class AccountServiceClient {

    private final WebClient webClient;

    public AccountServiceClient(WebClient.Builder builder,
                                @Value("${account.service.url:http://account-service}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public AccountDto getAccount(Long id) {
        return webClient.get()
                .uri("/api/accounts/{id}", id)
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    public AccountDto getAccountByNumber(String accountNumber) {
        return webClient.get()
                .uri("/api/accounts/number/{accountNumber}", accountNumber)
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    public AccountDto debit(Long accountId, BigDecimal amount) {
        return webClient.post()
                .uri("/api/accounts/{id}/debit", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("amount", amount))
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    public AccountDto credit(Long accountId, BigDecimal amount) {
        return webClient.post()
                .uri("/api/accounts/{id}/credit", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("amount", amount))
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    public static class AccountDto {
        private Long id;
        private Long userId;
        private String accountNumber;
        private BigDecimal balance;
        private String accountType;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }
    }
}
