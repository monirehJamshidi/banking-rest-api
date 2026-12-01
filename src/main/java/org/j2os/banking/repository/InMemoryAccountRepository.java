package org.j2os.banking.repository;

import org.j2os.banking.model.Account;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAccountRepository implements AccountRepository{

    private final Map<Long, Account> accounts = new HashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);

    public InMemoryAccountRepository() {
        accounts.put(1L, new Account(1L, "AT123456789", new BigDecimal("1500.00")));
    }

    @Override
    public Optional<Account> findById(Long id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public Account save(Account account) {
        Long keyId = idGenerator.incrementAndGet();
        accounts.put(keyId, new Account(keyId, account.getAccountNumber(), account.getBalance()));

        return accounts.get(keyId);
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return accounts.values().stream()
                .anyMatch(account -> accountNumber.equals(account.getAccountNumber()));
    }


}