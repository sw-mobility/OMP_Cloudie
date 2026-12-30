package com.hlmando.bffhlmando.repository;

import org.springframework.stereotype.Repository;

import com.hlmando.bffhlmando.global.dao.RedisDao;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class TokenRepository {

    private final RedisDao redisDao;

    // 로그아웃한 토큰을 만료 시각까지 블랙리스트로 보관
    public int setLogoutToken(String accessToken, Long expiration) {
        redisDao.setValues(accessToken, "logout", expiration);
        return 1;
    }

    // 블랙리스트에 없는(로그아웃되지 않은) 토큰이면 true
    public boolean checkAccessTokenIsInBlackList(String accessToken) {
        String logoutValue = redisDao.getValues(accessToken);
        return logoutValue == null || !logoutValue.equals("logout");
    }
}
