package com.elara.spring.app.bankapp.repositories;

import com.elara.spring.app.bankapp.entities.Account;
import com.elara.spring.app.bankapp.entities.AccountType;
import com.elara.spring.app.bankapp.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findAccountsByUser(User user);
    List<Account> findByUserAndAccountType(User username, AccountType type);
    boolean existsByAccountNumber(String accountNumber);
    Optional<Account> findByAccountNumber(String accountNumber);

}
