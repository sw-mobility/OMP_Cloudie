package com.hlmando.bffhlmando.global.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    @Value("${app.jwt.tokenSecretKey}")
    private String secret;

    @Bean
    public JwtTokenProvider jwtProvider() {
        return new JwtTokenProvider(secret);
    }
}
