package com.hlmando.bffhlmando.controller;

import com.hlmando.bffhlmando.dto.auth.LoginRequestDto;
import com.hlmando.bffhlmando.global.dto.ResponseDto;
import com.hlmando.bffhlmando.global.security.TokenCookieProvider;
import com.hlmando.bffhlmando.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenCookieProvider tokenCookieProvider;

    /**
     * 로그인
     * JWT 는 응답 본문에 담지 않고, 브라우저 스크립트에서 읽을 수 없는 HttpOnly 쿠키로만 내려준다.
     * 응답 본문에는 화면 표시에 필요한 사용자 정보만 담는다.
     */
    @PostMapping(value = "/login")
    public ResponseEntity<ResponseDto<?>> login(final @RequestBody LoginRequestDto loginRequestDto,
                                                HttpServletResponse httpResponse) {
        String accessToken = authService.login(loginRequestDto);

        tokenCookieProvider.addTokenCookie(httpResponse, accessToken);

        Map<String, Object> userInfo = authService.getLoginUserInfo(accessToken);

        return ResponseEntity.ok(ResponseDto.success(userInfo));
    }

    /**
     * 로그아웃
     * 토큰을 만료(블랙리스트) 처리하고 토큰 쿠키를 삭제한다.
     */
    @PostMapping(value = "/logout")
    public ResponseEntity<ResponseDto<?>> logout(HttpServletRequest httpRequest,
                                                 HttpServletResponse httpResponse) {
        String accessToken = TokenCookieProvider.resolveAccessToken(httpRequest);

        ResponseDto<?> responseDto;
        if (!StringUtils.hasText(accessToken)) {
            responseDto = ResponseDto.success();
        } else {
            responseDto = authService.logout(accessToken);
        }

        tokenCookieProvider.clearTokenCookie(httpResponse);

        return new ResponseEntity<>(responseDto,
                HttpStatus.valueOf(responseDto.getStatus()));
    }
}
