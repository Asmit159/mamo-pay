package com.mamopay.mamo_pay_core.controller;

import com.mamopay.mamo_pay_core.dto.BalanceResponse;
import com.mamopay.mamo_pay_core.dto.VpaResolveResponse;
import com.mamopay.mamo_pay_core.services.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable("accountId") String accountId){
        return ResponseEntity.ok(accountService.getBalance(accountId));
    }

    @GetMapping("/vpa/{vpa}")
    public ResponseEntity<VpaResolveResponse> resolveVpa(@PathVariable("vpa") String vpa){
        return ResponseEntity.ok(accountService.resolveVpa(vpa));
    }
}
