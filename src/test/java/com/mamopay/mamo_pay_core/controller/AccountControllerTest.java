package com.mamopay.mamo_pay_core.controller;

import com.mamopay.mamo_pay_core.dto.BalanceResponse;
import com.mamopay.mamo_pay_core.dto.VpaResolveResponse;
import com.mamopay.mamo_pay_core.exception.AccountNotFoundException;
import com.mamopay.mamo_pay_core.exception.InvalidVpaException;
import com.mamopay.mamo_pay_core.model.AccountStatus;
import com.mamopay.mamo_pay_core.services.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void getBalance_validAccountId_returns200AndBalancePayload() throws Exception {
        BalanceResponse balanceResponse = new BalanceResponse(
                "ACC1001",
                "jit@mamopay",
                "Jit Mondal",
                new BigDecimal("25000.50"),
                "INR"
        );
        when(accountService.getBalance("ACC1001")).thenReturn(balanceResponse);

        mockMvc.perform(get("/api/v1/accounts/ACC1001/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value("ACC1001"))
                .andExpect(jsonPath("$.vpa").value("jit@mamopay"))
                .andExpect(jsonPath("$.holderName").value("Jit Mondal"))
                .andExpect(jsonPath("$.balance").value(25000.50))
                .andExpect(jsonPath("$.currency").value("INR"));
    }

    @Test
    void getBalance_unknownAccountId_returns404() throws Exception {
        when(accountService.getBalance("ACC9999"))
                .thenThrow(new AccountNotFoundException("Account not found: ACC9999"));

        mockMvc.perform(get("/api/v1/accounts/ACC9999/balance"))
                .andExpect(status().isNotFound());
    }

    @Test
    void resolveVpa_activeAccount_returns200WithoutExposingBalance() throws Exception {
        VpaResolveResponse resolveResponse = new VpaResolveResponse(
                "jit@mamopay",
                "Jit Mondal",
                true,
                AccountStatus.ACTIVE
        );
        when(accountService.resolveVpa("jit@mamopay")).thenReturn(resolveResponse);

        mockMvc.perform(get("/api/v1/accounts/vpa/jit@mamopay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vpa").value("jit@mamopay"))
                .andExpect(jsonPath("$.holderName").value("Jit Mondal"))
                .andExpect(jsonPath("$.verified").value(true))
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").doesNotExist());
    }

    @Test
    void resolveVpa_invalidFormat_returns400() throws Exception {
        when(accountService.resolveVpa("bad-vpa"))
                .thenThrow(new InvalidVpaException("Invalid VPA format: bad-vpa"));

        mockMvc.perform(get("/api/v1/accounts/vpa/bad-vpa"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resolveVpa_unknownVpa_returns404() throws Exception {
        when(accountService.resolveVpa("ghost@mamopay"))
                .thenThrow(new AccountNotFoundException("No account with VPA ghost@mamopay exists"));

        mockMvc.perform(get("/api/v1/accounts/vpa/ghost@mamopay"))
                .andExpect(status().isNotFound());
    }
}