package org.j2os.banking.service;


import org.j2os.banking.dto.CreateAccountRequest;
import org.j2os.banking.exception.AccountNotFoundException;
import org.j2os.banking.exception.DuplicateAccountNumberException;
import org.j2os.banking.model.Account;
import org.j2os.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    public Account createAccount(CreateAccountRequest request) {

        boolean isExistAcc = accountRepository.existsByAccountNumber(request.getAccountNumber());
        if (isExistAcc)
            throw  new DuplicateAccountNumberException("Duplicate AccountNumber exist!");

        Account account = new Account(
                null,
                request.getAccountNumber(),
                request.getBalance()
        );

        Account savedAccount = accountRepository.save(account);

        return savedAccount;
    }




}
