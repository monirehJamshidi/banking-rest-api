package org.j2os.banking.dto;

import java.math.BigDecimal;

public class AccountResponse {

    private final Long id;
    private final String accountNumber;
    private final BigDecimal balance;

    public AccountResponse(Long id, String accountNumber, BigDecimal balance) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
