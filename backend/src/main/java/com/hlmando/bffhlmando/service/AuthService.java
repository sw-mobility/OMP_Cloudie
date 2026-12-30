package com.hlmando.bffhlmando.service;

import com.hlmando.bffhlmando.dto.MemberDto.MemberProfileDto;
import com.hlmando.bffhlmando.dto.auth.LoginRequestDto;
import com.hlmando.bffhlmando.global.dto.ResponseDto;
import com.hlmando.bffhlmando.global.dto.TokenDto;
import com.hlmando.bffhlmando.global.enums.CommonErrorCode;
import com.hlmando.bffhlmando.global.exception.BusinessLogicException;
import com.hlmando.bffhlmando.global.security.JwtTokenProvider;
import com.hlmando.bffhlmando.mapper.MemberMapper;
import com.hlmando.bffhlmando.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.hlmando.bffhlmando.enums.ServiceErrorCode.ERROR_NOT_MEMBER;
import static com.hlmando.bffhlmando.enums.ServiceErrorCode.ERROR_WRONG_PASSWORD;
import static com.hlmando.bffhlmando.global.enums.BusinessErrorCode.MEMBER_NOT_ACTIVATED;

@Slf4j
@Transactional
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final MemberMapper memberMapper;

    /**
     * 로그인
     *
     * @param loginRequestDto
     * @return accessToken (JWT)
     */
    @Transactional
    public String login(LoginRequestDto loginRequestDto) {
        MemberProfileDto member = memberMapper.selectMemberProfile(loginRequestDto.email())
                .orElseThrow(() -> new BusinessLogicException(ERROR_NOT_MEMBER));

        if (!Objects.equals(member.getStatus(), "Active")) {
            throw new BusinessLogicException(MEMBER_NOT_ACTIVATED);
        }

        checkPassword(loginRequestDto, member);

        // 1. Login ID/PW 를 기반으로 Authentication 객체 생성
        // 이때 authentication 는 인증 여부를 확인하는 authenticated 값이 false
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                loginRequestDto.email(),
                loginRequestDto.password());

        // 2. 실제 검증 (사용자 비밀번호 체크)이 이루어지는 부분
        // authenticate 매서드가 실행될 때 CustomUserDetailsService 에서 만든 loadUserByUsername 메서드가 실행
        Authentication authentication = authenticationManagerBuilder
                .getObject().authenticate(authenticationToken);

        // 3. 인증 정보를 기반으로 JWT 토큰 생성
        TokenDto tokenDto = jwtTokenProvider.generateTokenDto(authentication, member);

        // 4. member.last_login update
        HashMap<String, Object> params = new HashMap<>();
        params.put("email", loginRequestDto.email());

        LocalDateTime saved = LocalDateTime.now();
        params.put("last_login", Timestamp.valueOf(saved));

        memberMapper.updateLastLogin(params);

        Authentication authentication2 = jwtTokenProvider.getAuthentication(tokenDto.getAccessToken());
        SecurityContextHolder.getContext().setAuthentication(authentication2);

        return tokenDto.getAccessToken();
    }

    /**
     * 로그인 응답 본문에 담을 사용자 정보 (화면 표시용).
     * 토큰 자체는 응답 본문에 담지 않고 HttpOnly 쿠키로만 전달한다.
     *
     * @param accessToken
     * @return
     */
    public Map<String, Object> getLoginUserInfo(String accessToken) {
        Map<String, Object> userInfo = new HashMap<>();

        userInfo.put("email", jwtTokenProvider.getPayload(accessToken));
        userInfo.put("name", jwtTokenProvider.getClaimsValue(accessToken, "name"));
        userInfo.put("memId", jwtTokenProvider.getClaimsValue(accessToken, "memId"));
        userInfo.put("teamName", jwtTokenProvider.getClaimsValue(accessToken, "teamName"));
        userInfo.put("lastLogin", jwtTokenProvider.getClaimsValue(accessToken, "lastLogin"));
        userInfo.put("auth", jwtTokenProvider.getClaimsValue(accessToken, JwtTokenProvider.AUTHORITIES_KEY));

        return userInfo;
    }

    private void checkPassword(LoginRequestDto loginRequestDto, MemberProfileDto member) {
        if (!passwordEncoder.matches(loginRequestDto.password(), member.getPassword())) {
            throw new BusinessLogicException(ERROR_WRONG_PASSWORD);
        }
    }

    /**
     * 로그아웃
     *
     * @param accessToken
     * @return
     */
    @Transactional
    public ResponseDto<?> logout(String accessToken) {
        ResponseDto<?> responseDto;

        // accessToken 값이 Bearer ey.... 형태로 들어 오는 경우 접두어 제거
        if (accessToken.startsWith("Bearer ")) {
            accessToken = accessToken.substring(7).trim();
        }

        try {
            // 로그아웃 하고 싶은 토큰이 유효한 지 먼저 검증하기
            if (!jwtTokenProvider.validateToken(accessToken)) {
                throw new IllegalArgumentException("로그아웃 : 유효하지 않은 토큰입니다.");
            }

            // 해당 Access Token 유효시간을 가지고 와서 BlackList에 저장하기
            Long expiration = jwtTokenProvider.getExpiration(accessToken);
            tokenRepository.setLogoutToken(accessToken, expiration);

            responseDto = ResponseDto.success();
        } catch (Exception e) {
            log.error("logout failed", e);
            responseDto = ResponseDto.error(CommonErrorCode.ERROR_INTERNAL_SERVER);
        }

        return responseDto;
    }
}
