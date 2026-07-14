package com.elara.spring.app.bankapp.exceptions;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public String handlerUsernameNotFound(UserNotFoundException ex, Model model) {
        model.addAttribute("title", "Usuario no encontrado!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public String handlerAccountNotFound(AccountNotFoundException ex, Model model) {
        model.addAttribute("title", "Cuenta no encontrada!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(DestinationAccountNotFound.class)
    public String handlerDestinationAccountNotFound(DestinationAccountNotFound ex, Model model) {
        model.addAttribute("title", "Cuenta destino no encontrada!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(InactiveAccountException.class)
    public String handlerInactiveAccount(InactiveAccountException ex, Model model) {
        model.addAttribute("title", "Cuenta inactiva!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public String handlerInsufficientFunds(InsufficientFundsException ex, Model model) {
        model.addAttribute("title", "Fondos insuficientes!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(InvalidAmountException.class)
    public String handlerInvalidAmount(InvalidAmountException ex, Model model) {
        model.addAttribute("title", "Monto inválido!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(OriginAccountNotFound.class)
    public String handlerOriginAmountNotFound(OriginAccountNotFound ex, Model model) {
        model.addAttribute("title", "Cuenta origen no encontrada!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(SameAccountsException.class)
    public String handlerSameAccount(SameAccountsException ex, Model model) {
        model.addAttribute("title", "Transferencia inválida!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }

    @ExceptionHandler(ConcurrentTransactionException.class)
    public String handlerConcurrentException(ConcurrentTransactionException ex, Model model) {
        model.addAttribute("title", "Error de concurrencia en la aplicación!");
        model.addAttribute("message", ex.getMessage());

        return "errors/error";
    }
}
