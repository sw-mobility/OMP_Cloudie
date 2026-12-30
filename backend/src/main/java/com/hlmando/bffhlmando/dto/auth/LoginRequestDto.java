package com.hlmando.bffhlmando.dto.auth;

import java.util.Objects;

public record LoginRequestDto(String email,
                              String password) {
    public LoginRequestDto {
        Objects.requireNonNull(email);
        Objects.requireNonNull(password);
    }
}
