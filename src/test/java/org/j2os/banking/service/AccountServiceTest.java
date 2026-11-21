package org.j2os.banking.service;

import org.j2os.banking.exception.AccountNotFoundException;
import org.j2os.banking.model.Account;
import org.j2os.banking.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
}
