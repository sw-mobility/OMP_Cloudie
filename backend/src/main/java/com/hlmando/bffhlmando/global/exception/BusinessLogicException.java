package com.hlmando.bffhlmando.global.exception;

import com.hlmando.bffhlmando.enums.ServiceErrorCode;
import com.hlmando.bffhlmando.global.enums.BusinessErrorCode;
import com.hlmando.bffhlmando.global.enums.EnumErrorType;
import lombok.Getter;

public class BusinessLogicException extends RuntimeException{

    @Getter
    private EnumErrorType errorCode;

    public BusinessLogicException(EnumErrorType errorCode) {
        super(errorCode.getDescription());
        this.errorCode = errorCode;
    }

    public BusinessLogicException(String error) {
        super(error);
    }

}
