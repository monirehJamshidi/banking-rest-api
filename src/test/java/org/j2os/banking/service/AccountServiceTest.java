package org.j2os.banking.service;

import org.j2os.banking.dto.CreateAccountRequest;
import org.j2os.banking.exception.AccountNotFoundException;
import org.j2os.banking.exception.DuplicateAccountNumberException;
import org.j2os.banking.model.Account;
import org.j2os.banking.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldReturnAccountWhenAccountExists() {

        Account account = new Account(1L,"999", new BigDecimal("100.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        Account accountActual = accountService.getAccountById(account.getId());

        verify(accountRepository).findById(account.getId());

//        assertEquals(account, accountActual);
//        assertSame(account, accountActual);
        assertEquals(1L, accountActual.getId());
        assertEquals("999", accountActual.getAccountNumber());
        assertEquals(new BigDecimal("100.00"), accountActual.getBalance());
    }

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {

        Long accountId = 999L;

        when(accountRepository.findById(accountId))
                .thenReturn(Optional.empty());

        AccountNotFoundException exception =assertThrows(
                AccountNotFoundException.class,
                () ->accountService.getAccountById(accountId)
        );

        assertEquals("Account not found", exception.getMessage());

        verify(accountRepository).findById(accountId);
        verifyNoMoreInteractions(accountRepository);

    }

    @Test
    void shouldCreateAccountSuccessfully() {

        CreateAccountRequest request = new CreateAccountRequest(
                "AT987654321",
                new BigDecimal("500.00")
        );

        Account savedAccount = new Account(
                2L,
                "AT987654321",
                new BigDecimal("500.00")
        );

        when(accountRepository.save(any(Account.class)))
                .thenReturn(savedAccount);

        Account actualAccount = accountService.createAccount(request);

        ArgumentCaptor<Account> accountCaptor =
                ArgumentCaptor.forClass(Account.class);

        assertEquals(2L, actualAccount.getId());
        assertEquals("AT987654321", actualAccount.getAccountNumber());
        assertEquals(new BigDecimal("500.00"), actualAccount.getBalance());

        verify(accountRepository).save(accountCaptor.capture());

        Account capturedAccount = accountCaptor.getValue();

        assertEquals(null, capturedAccount.getId());
        assertEquals("AT987654321", capturedAccount.getAccountNumber());
        assertEquals(new BigDecimal("500.00"), capturedAccount.getBalance());
    }

    @Test
    void shouldThrowExceptionWhenAccountNumberAlreadyExists() {

        CreateAccountRequest request = new CreateAccountRequest(
                "AT987654321",
                new BigDecimal("500.00")
        );

        when(accountRepository.existsByAccountNumber(request.getAccountNumber()))
                .thenReturn(true);

        DuplicateAccountNumberException exception =assertThrows(
                DuplicateAccountNumberException.class,
                () ->accountService.createAccount(request)
        );

        assertEquals("Duplicate AccountNumber exist!", exception.getMessage());

        verify(accountRepository).existsByAccountNumber(request.getAccountNumber());
        verify(accountRepository, never()).save(any(Account.class));
    }
}
