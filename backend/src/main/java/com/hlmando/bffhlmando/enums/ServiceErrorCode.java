package com.hlmando.bffhlmando.enums;

import org.springframework.http.HttpStatus;

import com.hlmando.bffhlmando.global.enums.EnumErrorType;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum ServiceErrorCode implements EnumErrorType {

    // 로그인
    ERROR_NOT_MEMBER("M-F0100", "가입되지 않은 아이디", HttpStatus.BAD_REQUEST.value()),
    ERROR_WRONG_PASSWORD("M-F0101", "잘못된 비밀번호", HttpStatus.BAD_REQUEST.value()),
    ;

    private final String code;
    private final String description;
    private final Integer status;

    @Override
    public String getName() {
        return this.name();
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public Integer getStatus() {
        return this.status;
    }
}
