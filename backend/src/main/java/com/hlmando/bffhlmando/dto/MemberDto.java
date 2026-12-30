package com.hlmando.bffhlmando.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class MemberDto {

    /**
     * 로그인 처리에 필요한 회원 정보
     */
    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public static class MemberProfileDto {
        private int id;
        private String email;
        private String name;
        private String password;
        private String teamName;
        private String status;
        private String lastLogin;
    }
}
