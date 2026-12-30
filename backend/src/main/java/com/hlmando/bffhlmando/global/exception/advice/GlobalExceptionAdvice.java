package com.hlmando.bffhlmando.global.exception.advice;

import com.hlmando.bffhlmando.global.dto.ResponseDto;
import com.hlmando.bffhlmando.global.enums.CommonErrorCode;
import com.hlmando.bffhlmando.global.exception.BusinessLogicException;
import com.hlmando.bffhlmando.global.exception.ErrorResponse;
import com.hlmando.bffhlmando.global.exception.RuntimeSQLException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionAdvice {
    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST) //@Valid 예외
    public ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        return ErrorResponse.of(e.getBindingResult());
    }

    @ExceptionHandler(DataAccessException.class) //sql 예외 (mapper 예외)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ResponseDto<?>> dataAccessExceptionHandler(DataAccessException e) {
        return internalServerError(e);
    }

    @ExceptionHandler(RuntimeSQLException.class) //sql 예외 (mapper 예외)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ResponseDto<?>> runtimeSQLExceptionHandler(RuntimeSQLException e) {
        return internalServerError(e);
    }

    @ExceptionHandler(MyBatisSystemException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ResponseDto<?>> myBatisSystemExceptionHandler(MyBatisSystemException e) {
        return internalServerError(e);
    }

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<?> businessLogicExceptionHandler(BusinessLogicException e) {
        if (e.getErrorCode() == null) {
            return internalServerError(e);
        }
        return ResponseEntity.status(e.getErrorCode().getStatus()).body(ErrorResponse.of(e.getErrorCode()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationException(ConstraintViolationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorResponse.of(e.getConstraintViolations()));
    }


    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ResponseDto<?>> ExceptionHandler(Exception e) {
        return internalServerError(e);
    }

    /**
     * 내부 오류의 상세 내용(SQL, 클래스명, 스택 정보 등)은 서버 로그에만 남기고,
     * 응답에는 공통 오류 코드와 메시지만 내려준다.
     */
    private ResponseEntity<ResponseDto<?>> internalServerError(Exception e) {
        log.error("Internal server error", e);

        ResponseDto<?> responseDto = ResponseDto.error(CommonErrorCode.ERROR_INTERNAL_SERVER);

        return new ResponseEntity<>(responseDto, HttpStatus.valueOf(responseDto.getStatus()));
    }
}
