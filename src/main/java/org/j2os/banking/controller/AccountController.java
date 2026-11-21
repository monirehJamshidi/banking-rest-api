package org.j2os.banking.controller;

import org.j2os.banking.dto.AccountResponse;
import org.j2os.banking.mapper.AccountMapper;
import org.j2os.banking.model.Account;
import org.j2os.banking.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper accountMapper;

    public AccountController(AccountService accountService, AccountMapper accountMapper) {
        this.accountService = accountService;
        this.accountMapper = accountMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable Long id) {

        Account account = accountService.getAccountById(id);
        AccountResponse response = accountMapper.toResponse(account);

        return ResponseEntity.ok(response);
    }
}
