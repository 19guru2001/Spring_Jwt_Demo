package com.example.security.service;

import com.example.security.dto.*;
import com.example.security.model.Role;
import com.example.security.model.User;
import com.example.security.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final AuthenticationManager manager;

    public AuthService(UserRepository repo, PasswordEncoder encoder, JwtService jwtService, AuthenticationManager manager) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.manager = manager;
    }

    public AuthResponse register(RegisterRequest req) {

        // ✅ Prevent duplicate email
        if (repo.findByEmail(req.email()).isPresent()) {
            throw new RuntimeException("Email already registered!");
        }

        User u = new User();
        u.setName(req.name());
        u.setEmail(req.email());
        u.setPassword(encoder.encode(req.password()));

        // ✅ IMPORTANT FIX (role must not be null)
        u.setRole(Role.USER);

        repo.save(u);

        return new AuthResponse(jwtService.generateToken(u), "Bearer");
    }

    public AuthResponse login(AuthRequest req) {
        manager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );

        User u = repo.findByEmail(req.email()).orElseThrow(
                () -> new RuntimeException("User not found!")
        );

        return new AuthResponse(jwtService.generateToken(u), "Bearer");
    }
}

