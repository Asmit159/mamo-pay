package com.mamopay.mamo_pay_core.services;

import com.mamopay.mamo_pay_core.dto.BalanceResponse;
import com.mamopay.mamo_pay_core.dto.VpaResolveResponse;
import com.mamopay.mamo_pay_core.exception.AccountNotFoundException;
import com.mamopay.mamo_pay_core.exception.InvalidVpaException;
import com.mamopay.mamo_pay_core.model.Account;
import com.mamopay.mamo_pay_core.model.AccountStatus;
import com.mamopay.mamo_pay_core.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.regex.Pattern;


@Service
public class AccountService {
    private final AccountRepository accountRepo;
    private static final Pattern pattern = Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]{1,48}[a-zA-Z0-9]@[a-zA-Z]{2,15}$");

    AccountService(AccountRepository accountRepo){
        this.accountRepo = accountRepo;
    }

    public BalanceResponse getBalance(String accountId){
        if(accountId == null || accountId.isBlank()){
            throw new AccountNotFoundException("Account ID must not be blank");
        }
        Account account = accountRepo.findByAccountId(accountId.trim()).orElseThrow(() -> new AccountNotFoundException("Account Not Found " + accountId));

        return new BalanceResponse(
                account.getAccountId(),
                account.getVpa(),
                account.getHolderName(),
                account.getBalance(),
                account.getCurrency()
        );
    }

    public VpaResolveResponse resolveVpa(String vpa){
        if(vpa == null || vpa.isBlank()){
            throw new InvalidVpaException("VPA must not be blank");
        }

        String normalizedVpa = vpa.trim().toLowerCase(Locale.ROOT);

        if(!pattern.matcher(normalizedVpa).matches()) throw new InvalidVpaException("VPA must match the pattern");

        Account account = accountRepo.findByVpaIgnoreCase(normalizedVpa).orElseThrow(() -> new AccountNotFoundException("No account with VPA " + normalizedVpa + " exists"));

        return new VpaResolveResponse(
                account.getVpa(),
                account.getHolderName(),
                account.getStatus() == AccountStatus.ACTIVE,
                account.getStatus()
        );
    }
}
