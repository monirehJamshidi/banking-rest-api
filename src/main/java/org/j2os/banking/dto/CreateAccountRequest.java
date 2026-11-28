package org.j2os.banking.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public class CreateAccountRequest {

    private final String accountNumber;
    private final BigDecimal balance;

    @JsonCreator
    public CreateAccountRequest(
            @JsonProperty("accountNumber") String accountNumber,
            @JsonProperty("balance") BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
