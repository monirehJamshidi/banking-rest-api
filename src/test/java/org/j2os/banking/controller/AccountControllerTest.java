package org.j2os.banking.controller;


import org.j2os.banking.dto.CreateAccountRequest;
import org.j2os.banking.exception.AccountNotFoundException;
import org.j2os.banking.exception.DuplicateAccountNumberException;
import org.j2os.banking.mapper.AccountMapper;
import org.j2os.banking.model.Account;
import org.j2os.banking.service.AccountService;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsInAnyOrder;

@WebMvcTest(AccountController.class)
@Import(AccountMapper.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void shouldReturnAccountWhenAccountExists() throws Exception {

        Account account = new Account(
          1L,
          "999",
                new  BigDecimal("100.00")
        );

        when(accountService.getAccountById(1L)).thenReturn(account);

        mockMvc.perform(get("/api/accounts/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountNumber").value("999"))
                .andExpect(jsonPath("$.balance").value(100.00));

    }

    @Test
    void shouldReturn404WhenAccountDoesNotExist() throws Exception {

        Long accountId = 999L;

        // TODO 1: Configure mock to throw AccountNotFoundException
        when(accountService.getAccountById(accountId))
                .thenThrow(new AccountNotFoundException("Account not found"));

        // TODO 2: Send GET request to /api/accounts/999

        // TODO 3: Check HTTP 404

        // TODO 4: Check JSON message

        // TODO 5: Check JSON path
        mockMvc.perform(get("/api/accounts/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Account not found"))
                .andExpect(jsonPath("$.path").value("/api/accounts/999"));
    }

    @Test
    void shouldCreateAccountSuccessfully() throws Exception {

        Account account = new Account(
                2L,
                "AT987654321",
                new BigDecimal("500.00")
        );

        when(accountService.createAccount(any(CreateAccountRequest.class)))
                .thenReturn(account);

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "accountNumber": "AT987654321",
                    "balance": 500.00
                }
                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.accountNumber").value("AT987654321"))
                .andExpect(jsonPath("$.balance").value(500.00));

    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "accountNumber": "",
                    "balance": -500.00
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/accounts"))
                .andExpect(jsonPath("$.validationErrors.length()").value(2))
                .andExpect(jsonPath("$.validationErrors[*].field",
                        containsInAnyOrder("accountNumber", "balance")));

        verifyNoInteractions(accountService);
    }

    @Test
    void shouldReturn400WhenBalanceIsNull() throws Exception {

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "accountNumber": "AT987654321",
                    "balance": null
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.length()").value(1))
                .andExpect(jsonPath("$.validationErrors[0].field").value("balance"));

        verifyNoInteractions(accountService);
    }

    @Test
    void shouldReturnSuccessWhenBalanceIsZero() throws Exception {

        Account account = new Account(
                2L,
                "AT987654321",
                new BigDecimal("0.00")
        );

        when(accountService.createAccount(any(CreateAccountRequest.class)))
                .thenReturn(account);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "accountNumber": "AT987654321",
                    "balance": 0.00
                }
                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.accountNumber").value("AT987654321"))
                .andExpect(jsonPath("$.balance").value(0.00));


        verify(accountService).createAccount(any(CreateAccountRequest.class));
    }

    @Test
    void shouldReturn400WhenAccountNumberContainsOnlyWhitespace() throws Exception {

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "accountNumber": "   ",
                    "balance": 500.00
                }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.length()").value(1))
                .andExpect(jsonPath("$.validationErrors[0].field").value("accountNumber"));

        verifyNoInteractions(accountService);
    }

    @Test
    void shouldReturn409WhenAccountNumberAlreadyExists() throws Exception {

        when(accountService.createAccount(any(CreateAccountRequest.class)))
                .thenThrow(new DuplicateAccountNumberException(
                        "Duplicate AccountNumber exist!"
                ));

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                    "accountNumber": "AT987654321",
                    "balance": 500.00
                }
                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Duplicate AccountNumber exist!"))
                .andExpect(jsonPath("$.path").value("/api/accounts"));
    }
}
