package org.j2os.banking.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public class CreateAccountRequest {

    @NotBlank
    private final String accountNumber;

    @NotNull
    @DecimalMin("0.00")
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
