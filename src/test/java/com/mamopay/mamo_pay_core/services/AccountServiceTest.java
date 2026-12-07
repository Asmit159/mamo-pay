package com.mamopay.mamo_pay_core.services;

import com.mamopay.mamo_pay_core.dto.BalanceResponse;
import com.mamopay.mamo_pay_core.dto.VpaResolveResponse;
import com.mamopay.mamo_pay_core.exception.AccountNotFoundException;
import com.mamopay.mamo_pay_core.exception.InvalidVpaException;
import com.mamopay.mamo_pay_core.model.Account;
import com.mamopay.mamo_pay_core.model.AccountStatus;
import com.mamopay.mamo_pay_core.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void getBalance_existingAccount_returnsExactBalance() {
        Account account = new Account(
                "ACC1001",
                "jit@mamopay",
                "Jit Mondal",
                new BigDecimal("25000.75"),
                AccountStatus.ACTIVE
        );
        when(accountRepository.findByAccountId("ACC1001")).thenReturn(Optional.of(account));

        BalanceResponse response = accountService.getBalance("  ACC1001  ");

        assertEquals("ACC1001", response.accountId());
        assertEquals("jit@mamopay", response.vpa());
        assertEquals("Jit Mondal", response.holderName());
        assertEquals(0, new BigDecimal("25000.75").compareTo(response.balance()));
        assertEquals("INR", response.currency());
        verify(accountRepository).findByAccountId("ACC1001");
    }

    @Test
    void getBalance_unknownAccount_throwsAccountNotFoundException() {
        when(accountRepository.findByAccountId("ACC9999")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getBalance("ACC9999"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void getBalance_blankOrNullAccountId_throwsAccountNotFoundException(String invalidId) {
        assertThrows(AccountNotFoundException.class, () -> accountService.getBalance(invalidId));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void resolveVpa_activeAccountWithMixedCaseAndWhitespace_returnsVerifiedTrue() {
        Account account = new Account(
                "ACC1001",
                "jit@mamopay",
                "Jit Mondal",
                new BigDecimal("25000.00"),
                AccountStatus.ACTIVE
        );
        when(accountRepository.findByVpaIgnoreCase("jit@mamopay")).thenReturn(Optional.of(account));

        VpaResolveResponse response = accountService.resolveVpa("  JIT@MamoPay  ");

        assertEquals("jit@mamopay", response.vpa());
        assertEquals("Jit Mondal", response.holderName());
        assertTrue(response.verified());
        assertEquals(AccountStatus.ACTIVE, response.accountStatus());
        verify(accountRepository).findByVpaIgnoreCase("jit@mamopay");
    }

    @Test
    void resolveVpa_frozenAccount_returnsVerifiedFalse() {
        Account frozenAccount = new Account(
                "ACC1003",
                "frozen@mamopay",
                "Frozen User",
                new BigDecimal("500.00"),
                AccountStatus.FROZEN
        );
        when(accountRepository.findByVpaIgnoreCase("frozen@mamopay")).thenReturn(Optional.of(frozenAccount));

        VpaResolveResponse response = accountService.resolveVpa("frozen@mamopay");

        assertEquals("frozen@mamopay", response.vpa());
        assertEquals("Frozen User", response.holderName());
        assertFalse(response.verified());
        assertEquals(AccountStatus.FROZEN, response.accountStatus());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "no-at-symbol", "user@", "@mamopay", "user@@mamopay", "user@mamo.pay"})
    void resolveVpa_malformedVpa_throwsInvalidVpaException(String badVpa) {
        assertThrows(InvalidVpaException.class, () -> accountService.resolveVpa(badVpa));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void resolveVpa_unregisteredValidVpa_throwsAccountNotFoundException() {
        when(accountRepository.findByVpaIgnoreCase("ghost@mamopay")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.resolveVpa("ghost@mamopay"));
    }
}
