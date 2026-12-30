package com.hlmando.bffhlmando.global.cors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class CorsConfig implements WebMvcConfigurer {

    // 허용할 도메인 (콤마로 구분, 환경변수 CORS_ALLOWED_ORIGINS 로 설정)
    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 허용할 엔드포인트 패턴
            .allowedOrigins(allowedOrigins) // 허용할 도메인
            .allowedMethods("GET", "POST") // 허용할 HTTP 메서드
            .allowCredentials(true) // 인증 정보 허용
            .maxAge(3600); // preflight 요청 캐싱 시간 (초)
    }
}
