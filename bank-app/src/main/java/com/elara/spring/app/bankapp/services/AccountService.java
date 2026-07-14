package com.elara.spring.app.bankapp.services;

import com.elara.spring.app.bankapp.entities.Account;
import com.elara.spring.app.bankapp.entities.AccountStatus;
import com.elara.spring.app.bankapp.entities.AccountType;
import com.elara.spring.app.bankapp.entities.User;
import com.elara.spring.app.bankapp.exceptions.AccountNotFoundException;
import com.elara.spring.app.bankapp.repositories.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AccountService{

    private final AccountRepository accountRepository;
    private final Random random = new Random();

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    //Crear cuenta
    public void createAccount(AccountType accountType, User user, BigDecimal initialDeposit){
        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(accountType);
        account.setBalance(initialDeposit);
        account.setUser(user);
        accountRepository.save(account);
    }

    private String generateAccountNumber(){
        String accountNumber;
        do{
            int digits = 10000000 + random.nextInt(90000000);
            accountNumber = "ACC" + digits;
        }while(accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }


}
