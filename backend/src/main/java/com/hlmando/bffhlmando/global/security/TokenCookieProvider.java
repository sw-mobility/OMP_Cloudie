package com.hlmando.bffhlmando.global.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * JWT 를 HttpOnly 쿠키로 주고받기 위한 도구.
 * HttpOnly 쿠키는 브라우저 스크립트(document.cookie 등)에서 읽을 수 없으므로
 * XSS 로 토큰이 탈취되는 것을 막을 수 있다.
 */
@Component
public class TokenCookieProvider {

    public static final String ACCESS_TOKEN_COOKIE = "accessToken";

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    private static final String ACCESS_TOKEN_PATH = "/";

    // HTTPS 환경에서는 반드시 true 로 설정 (환경변수 COOKIE_SECURE)
    @Value("${app.cookie.secure:false}")
    private boolean secure;

    // 다른 사이트에서 보낸 요청에는 쿠키를 싣지 않도록 하여 CSRF 를 막는다 (환경변수 COOKIE_SAME_SITE)
    @Value("${app.cookie.same-site:Strict}")
    private String sameSite;

    // accessToken 쿠키 유지 시간(초) (환경변수 COOKIE_MAX_AGE_SECONDS)
    @Value("${app.cookie.max-age-seconds:14400}")
    private long accessTokenMaxAgeSeconds;

    /**
     * 로그인 시 토큰을 HttpOnly 쿠키로 내려준다.
     */
    public void addTokenCookie(HttpServletResponse response, String accessToken) {
        response.addHeader(HttpHeaders.SET_COOKIE,
                buildCookie(accessToken, Duration.ofSeconds(accessTokenMaxAgeSeconds)).toString());
    }

    /**
     * 로그아웃 시 토큰 쿠키를 삭제한다.
     */
    public void clearTokenCookie(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE,
                buildCookie("", Duration.ZERO).toString());
    }

    private ResponseCookie buildCookie(String value, Duration maxAge) {
        return ResponseCookie.from(ACCESS_TOKEN_COOKIE, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path(ACCESS_TOKEN_PATH)
                .maxAge(maxAge)
                .build();
    }

    /**
     * 요청에서 accessToken 을 꺼낸다.
     * 브라우저는 HttpOnly 쿠키로, 그 외 API 클라이언트는 Authorization 헤더(Bearer)로 전달한다.
     */
    public static String resolveAccessToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length()).trim();
        }
        return getCookieValue(request, ACCESS_TOKEN_COOKIE);
    }

    private static String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
