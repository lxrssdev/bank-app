package com.elara.spring.app.bankapp.services;

import com.elara.spring.app.bankapp.entities.Role;
import com.elara.spring.app.bankapp.entities.User;
import com.elara.spring.app.bankapp.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registrar usuario
    public void registerUser(String username, String password) {
        Optional<User> existingUser = userRepository.findByUsername(username); //Comprobamos que el usuario no exista
        if(existingUser.isPresent()){
            throw new RuntimeException("El usuario ya existe!");
        }

        //Crear un nuevo usuario
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password)); //TODO: Encriptar
        newUser.setRole(Role.USER);
        userRepository.save(newUser);
    }

}
