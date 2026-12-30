package com.hlmando.bffhlmando.global.exception;

public class RuntimeSQLException extends RuntimeException {


    public RuntimeSQLException(String msg) {
        super(msg);
    }

    public RuntimeSQLException(String msg, Throwable cause) {
        super(msg, cause);
    }


}
