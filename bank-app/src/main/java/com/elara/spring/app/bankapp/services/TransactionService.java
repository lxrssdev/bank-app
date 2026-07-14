package com.elara.spring.app.bankapp.services;

import com.elara.spring.app.bankapp.entities.*;
import com.elara.spring.app.bankapp.exceptions.*;
import com.elara.spring.app.bankapp.repositories.AccountRepository;
import com.elara.spring.app.bankapp.repositories.TransactionRepository;
import com.elara.spring.app.bankapp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
@Transactional(isolation = Isolation.SERIALIZABLE) //isolation.Serializable -> phantom reads
public class TransactionService {


    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final Random random = new Random();
    private final UserRepository userRepository;


    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository, UserRepository userRepository){
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // depositar dinero a una cuenta
    @Retryable(value={
            ObjectOptimisticLockingFailureException.class,
            CannotAcquireLockException.class,
            DeadlockLoserDataAccessException.class
    }, maxAttempts = 3, backoff = @Backoff(delay = 400))
    public void deposit(Long accountId, BigDecimal amount, String description){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Cuenta no encontrada"));
        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("El estatus de la cuenta es: " + account.getStatus());
        }
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("Cantidad invalida!");
        }
        BigDecimal accBalance = account.getBalance();
        BigDecimal finalBalance = accBalance.add(amount);
        account.setBalance(finalBalance); //deposito
        accountRepository.save(account); // persistimos el deposito
        //Guardar transaccion
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setOriginAccount(account);
        transactionRepository.save(transaction); // guardamos la transaccion
    }

    //retirar dinero de una cuenta
    @Retryable(value = {
            ObjectOptimisticLockingFailureException.class,
            CannotAcquireLockException.class,
            DeadlockLoserDataAccessException.class
        },
        maxAttempts = 3,
            backoff = @Backoff(delay = 400)
    )
    public void withdraw(Long accountId, BigDecimal amount, String description){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Cuenta no encontrada!"));

        BigDecimal finalBalance = getBigDecimal(amount, account);
        account.setBalance(finalBalance); // actualizar el dinero de la cuenta
        accountRepository.save(account); //actualizar la cuenta
        //guardar transaccion
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.WITHDRAW);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setOriginAccount(account);
        transactionRepository.save(transaction); //guardamos la transaccion
    }

    //transferencia
    @Retryable(
            value = {
                    ObjectOptimisticLockingFailureException.class,
                    CannotAcquireLockException.class,
                    DeadlockLoserDataAccessException.class
            },
            maxAttempts = 3,
            backoff = @Backoff(delay = 400)
    )
    public void transfer(String originAccountNumber, String destinationAccountNumber, BigDecimal amount, String description){

        Account originAccount = accountRepository.findByAccountNumber(normalizeAccountNumber(originAccountNumber))
                .orElseThrow(() -> new OriginAccountNotFound("Cuenta origen no encontrada!"));
        Account destinationAccount = accountRepository.findByAccountNumber(normalizeAccountNumber(destinationAccountNumber))
                .orElseThrow(() -> new DestinationAccountNotFound("Cuenta destino no encontrada!"));

        if(originAccount.getId().equals(destinationAccount.getId())){
            throw new SameAccountsException("Las cuentas son iguales!");
        }
        if(originAccount.getStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("Cuenta origen inactiva!");
        }
        if(destinationAccount.getStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("Cuenta destino inactiva!");
        }
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("Cantidad invalida!");
        }
        //validar saldo suficiente en cuenta origen
        if(originAccount.getBalance().compareTo(amount) < 0){
            throw new InsufficientFundsException("Fondos insuficientes!");
        }

        //obtener balances de ambas cuentas
        BigDecimal originAccountBalance = originAccount.getBalance();
        BigDecimal destinationAccountBalance = destinationAccount.getBalance();
        //restar dinero de cuenta origen
        originAccount.setBalance(originAccountBalance.subtract(amount));
        accountRepository.save(originAccount);
        //agregar dinero a cuenta destino
        destinationAccount.setBalance(destinationAccountBalance.add(amount));
        accountRepository.save(destinationAccount);

        //Guardar transferencia
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setOriginAccount(originAccount);
        transaction.setDestinationAccount(destinationAccount);
        transactionRepository.save(transaction);
    }

    //obtener transacciones por cuenta
    public List<Transaction> getTransactionsByAccount(Long accountId){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(()->new AccountNotFoundException("Cuenta no encontrada!"));
        return transactionRepository.findTransactionsByAccountId(accountId);
    }

    private static BigDecimal getBigDecimal(BigDecimal amount, Account account) {
        if(account.getStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("El estatus de la cuenta es: " + account.getStatus());
        }
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("Cantidad invalida!");
        }
        if(amount.compareTo(account.getBalance()) > 0){
            throw new InsufficientFundsException("Fondos insuficientes en la cuenta!");
        }
        BigDecimal accBalance = account.getBalance();
        return accBalance.subtract(amount);
    }

    //Obtener las cuentas
    public List<Account> getCheckingAccount(String username){
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("El usuario no existe"));
        return accountRepository.findByUserAndAccountType(user, AccountType.CHECKING);
    }

    //Normalizar el numero de cuenta
    public String normalizeAccountNumber(String accountNumber){
        return accountNumber.replaceAll("\\s+", "").toUpperCase();
    }

    @Recover
    public void recover(ObjectOptimisticLockingFailureException e,
                        String originAccountNumber,
                        String destinationAccountNumber,
                        BigDecimal amount,
                        String description) {

        throw new ConcurrentTransactionException("No se pudo completar la transaccion despues de varios intentos!");
    }
    @Recover
    public void recover(CannotAcquireLockException e,
                        String originAccountNumber,
                        String destinationAccountNumber,
                        BigDecimal amount,
                        String description) {

        throw new ConcurrentTransactionException("Error de Lock en transferencia!");
    }
    @Recover
    public void recover(DeadlockLoserDataAccessException e,
                        String originAccountNumber,
                        String destinationAccountNumber,
                        BigDecimal amount,
                        String description) {

        throw new ConcurrentTransactionException("DeadLock en transferencia!");
    }



}
