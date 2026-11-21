package org.j2os.banking.mapper;

import org.j2os.banking.dto.AccountResponse;
import org.j2os.banking.model.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountMapperTest {

    @Test
    void shouldMapAccountToAccountResponse() {
        Account account = new Account(
                1L,
                "999",
                new BigDecimal("100.00")
        );

        AccountMapper accountMapper = new AccountMapper();
        AccountResponse accountResponse = accountMapper.toResponse(account);
        assertEquals(account.getId(),accountResponse.getId());
        assertEquals(account.getAccountNumber(),accountResponse.getAccountNumber());
        assertEquals(account.getBalance(),accountResponse.getBalance());
    }
}
