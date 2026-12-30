package com.hlmando.bffhlmando.global.enums;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum CommonErrorCode implements EnumErrorType {
    // 공통 오류
    ERROR_INTERNAL_SERVER("CO-F0001", "서버오류", HttpStatus.INTERNAL_SERVER_ERROR.value()),
    ERROR_UNAUTHORIZED("CO-F0002", "접근권한 없음", HttpStatus.UNAUTHORIZED.value()),
    ERROR_NEED_PARAM("CO-F0003", "필수 파라미터 부족", HttpStatus.BAD_REQUEST.value())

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
