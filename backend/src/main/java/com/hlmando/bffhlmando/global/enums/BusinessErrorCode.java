package com.hlmando.bffhlmando.global.enums;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
public enum BusinessErrorCode implements EnumErrorType {
    MEMBER_NOT_ACTIVATED("BEC-F0037", "Only activated members can participate", HttpStatus.BAD_REQUEST.value());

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
