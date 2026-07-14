/*package com.elara.spring.app.bankapp;

import com.elara.spring.app.bankapp.exceptions.InsufficientFundsException;
import com.elara.spring.app.bankapp.services.TransactionService;

import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class ConcurrencyTest implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ConcurrencyTest.class);
    private final TransactionService transactionService;
    public ConcurrencyTest(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @Override
    public void run(String... args) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        Runnable task1 = () -> {

            int intentos = 0;
            boolean completado = false;
            while(!completado && intentos < 3){
                try{
                    transactionService.withdraw(3L, new BigDecimal("800"), "Retiro 1");
                    completado = true;
                    log.info("Retiro 1 completado");
                }catch (DeadlockLoserDataAccessException | CannotAcquireLockException |
                        ObjectOptimisticLockingFailureException | InsufficientFundsException e){
                    //Capturamos la exception
                    intentos++;
                    try{
                        Thread.sleep(200);
                    }catch (InterruptedException ex){
                        log.warn("Error en el delay");
                    }
                    log.warn("Error en el retiro 1: La cuenta fue modificada por otra transaccion, intente de nuevo!");
                }
            }


        };

        Runnable task2 = () -> {

            int intentos = 0;
            boolean completado = false;

            while(!completado && intentos < 3){
                try{
                    transactionService.withdraw(3L, new BigDecimal("800"), "Retiro 2");
                    completado = true;
                    log.info("Retiro 2 completado!");
                }catch(DeadlockLoserDataAccessException | CannotAcquireLockException | ObjectOptimisticLockingFailureException |
                       InsufficientFundsException e){
                    intentos++;
                    try{
                        Thread.sleep(200);
                    }catch (InterruptedException ex){
                        log.warn("Error en el delay!");
                    }
                    log.warn("Error en el retiro 2: La cuenta fue modificada por otra transaccion, intente de nuevo!");
                }
            }


        };

        executor.submit(task1);
        executor.submit(task2);

        executor.shutdown();

    }
}*/
