package org.j2os.banking.mapper;

import org.j2os.banking.dto.AccountResponse;
import org.j2os.banking.model.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance()
        );
    }
}
