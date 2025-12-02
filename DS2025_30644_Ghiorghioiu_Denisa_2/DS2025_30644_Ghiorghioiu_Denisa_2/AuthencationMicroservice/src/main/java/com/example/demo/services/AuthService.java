package com.example.demo.services;

import com.example.demo.dtos.LoginDTO;
import com.example.demo.dtos.RegisterDTO;
import com.example.demo.dtos.UserProfileDTO;
import com.example.demo.entities.Role;
import com.example.demo.entities.UserCredentials;
import com.example.demo.repositories.UserCredentialsRepository;
import org.springframework.stereotype.Service;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class AuthService {
    private final UserCredentialsRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;
    private final WebClient webClient;
    public AuthService(
            UserCredentialsRepository userRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            WebClient webClient
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.webClient = webClient;
    }

    public UserCredentials register(RegisterDTO input) {
        UserCredentials user = new UserCredentials()
                .setFullName(input.getName())
                .setEmail(input.getEmail())
                .setPassword(passwordEncoder.encode(input.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);

        UserProfileDTO profileDTO = new UserProfileDTO(
                user.getId(), // 👈 TRIMITE ACUM UUID-UL PERSISTENT
                input.getName(),
                input.getAddress(),
                input.getAge()
        );

        Mono<Void> response = webClient.post()
                .uri("/people/from-auth")
                .bodyValue(profileDTO)
                .retrieve()
                .bodyToMono(Void.class);
        response.subscribe(
                unused -> System.out.println("Trimis cu succes către user-service"),
                error -> System.err.println("Eroare la trimiterea către user-service: " + error.getMessage())
        );

        return user;
    }
    public UserCredentials registerByAdmin(RegisterDTO input, Role role) {
        UserCredentials user = new UserCredentials()
                .setFullName(input.getName())
                .setEmail(input.getEmail())
                .setPassword(passwordEncoder.encode(input.getPassword()));

        user.setRole(role);

        userRepository.save(user);


        UserProfileDTO profileDTO = new UserProfileDTO(
                user.getId(),
                input.getName(),
                input.getAddress(),
                input.getAge()
        );

        webClient.post()
                .uri("/people/from-auth")
                .bodyValue(profileDTO)
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();

        return user;
    }
    public UserCredentials authenticate(LoginDTO input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        return userRepository.findByEmail(input.getEmail())
                .orElseThrow();
    }

    public void deleteUserCredentials(String userId) {
        try {
            java.util.UUID uuid = java.util.UUID.fromString(userId);
            userRepository.deleteById(uuid);
            System.out.println("UserCredentials deleted for userId: " + userId);
        } catch (Exception e) {
            System.err.println("Error deleting UserCredentials: " + e.getMessage());
        }
    }

}
