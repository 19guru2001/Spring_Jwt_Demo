package com.example.security.dto;

public record AuthResponse(
        String token,
        String type
) {
    public AuthResponse(String token, long expiresIn, UserResponse user) {
        this(token, "Bearer");
    }
}