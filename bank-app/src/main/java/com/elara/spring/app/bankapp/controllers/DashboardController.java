package com.elara.spring.app.bankapp.controllers;

import com.elara.spring.app.bankapp.entities.*;
import com.elara.spring.app.bankapp.exceptions.UserNotFoundException;
import com.elara.spring.app.bankapp.repositories.AccountRepository;
import com.elara.spring.app.bankapp.repositories.UserRepository;
import com.elara.spring.app.bankapp.services.AccountService;
import com.elara.spring.app.bankapp.services.TransactionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public DashboardController(UserRepository userRepository, AccountRepository accountRepository, AccountService accountService, TransactionService transactionService) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal){
        model.addAttribute("title", "BankApp | Panel de control");
        String username = principal.getName(); //Obtenemos el nombre del usuario autenticado
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado!")); //buscamos usuario con el nombre autenticado
        //obtenemos todas las cuentas linkeadas al usuario
        List<Account> accounts = accountRepository.findAccountsByUser(user);
        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts);
        return "dashboard";
    }

    @GetMapping("/form-account")
    public String createAccount(Model model){
        model.addAttribute("title", "BankApp | Abrir una cuenta nueva");

        model.addAttribute("accountForm", new AccountForm());
        return "formAccount";
    }

    @PostMapping("/create-account")
    public String createAccount(@ModelAttribute AccountForm accountForm, Authentication auth){
        //Obtener el username del usuario autenticado
        String username = auth.getName();
        //Buscar usuario en la bd
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Usuario no encontrado!"));
        //Crear la cuenta en la bd
        accountService.createAccount(AccountType.valueOf(accountForm.getAccountType().toString()), user, accountForm.getInitialDeposit());

        return "redirect:/dashboard";
    }

    @PostMapping("/accounts-create")
    public String createAccount(){
        return "redirect:/dashboard";
    }

    @GetMapping("/transfer-form")
    public String showTransfer(Model model){
        model.addAttribute("title", "BankApp | Transferencia");
        model.addAttribute("transferForm", new TransferFormDto());
        return "transferForm";
    }

    @PostMapping("/process-transfer")
    public String makeTransfer(Model model, TransferFormDto transferFormDto, Authentication auth){
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Usuario no encontrado!"));
        String originAccountNumber = transferFormDto.getOriginAccountNumber();
        String destinationAccountNumber = transferFormDto.getDestinationAccountNumber();
        BigDecimal amount = transferFormDto.getAmount();
        String description = transferFormDto.getDescription();
        System.out.println("origin account: " + originAccountNumber);
        System.out.println("destination account: " + destinationAccountNumber);
        System.out.println("amount: " + amount);
        System.out.println("description: " + description);

        transactionService.transfer(originAccountNumber, destinationAccountNumber, amount, description);

        return "redirect:/dashboard";
    }

}
