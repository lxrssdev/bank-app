package com.elara.spring.app.bankapp.controllers;

import com.elara.spring.app.bankapp.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService){
        this.userService = userService;
    }

    // mostrar formulario
    @GetMapping("/register")
    public String showRegisterForm(Model model){
        model.addAttribute("title", "Registro | BankApp");
        return "register";
    }

    @GetMapping("/login")
    public String showLogin(Model model){
        model.addAttribute("title", "Inicia sesión | BankApp");
        return "login";
    }

    //procesar el formulario
    @PostMapping("/register")
    public String registerUser(@RequestParam String username, @RequestParam String password){
        userService.registerUser(username, password);
        return "redirect:/login";
    }

}
