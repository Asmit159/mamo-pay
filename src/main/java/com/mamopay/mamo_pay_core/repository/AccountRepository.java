package com.mamopay.mamo_pay_core.repository;

import com.mamopay.mamo_pay_core.model.Account;
import com.mamopay.mamo_pay_core.model.AccountStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AccountRepository {
    private ConcurrentHashMap<String, Account> accountIdDB;
    private ConcurrentHashMap<String, Account> vpaDB;

    AccountRepository(){
        this.accountIdDB = new ConcurrentHashMap<>();
        this.vpaDB = new ConcurrentHashMap<>();

        save(new Account("ACC1001", "jit@mamopay", "Jit Mondal", new BigDecimal("25000.00"), AccountStatus.ACTIVE));
        save(new Account("ACC1002", "asmit@mamopay", "Asmit Mandal", new BigDecimal("18500.50"), AccountStatus.ACTIVE));
        save(new Account("ACC1003", "frozen@mamopay", "Frozen User", new BigDecimal("500.00"), AccountStatus.FROZEN));
    }

    public Optional<Account> findByAccountId(String accountId){
        if(accountId == null) return Optional.empty();
        return Optional.ofNullable(accountIdDB.get(accountId));
    }

    public Optional<Account> findByVpaIgnoreCase(String vpa){
        if(vpa == null) return Optional.empty();
        return Optional.ofNullable(vpaDB.get(vpa.trim().toLowerCase(Locale.ROOT)));
    }

    public void save(Account user){
        if(user == null) return;

        accountIdDB.put(user.getAccountId(), user);
        vpaDB.put(user.getVpa(), user);
    }
}
