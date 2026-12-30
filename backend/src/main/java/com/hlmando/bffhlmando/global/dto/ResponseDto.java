package com.hlmando.bffhlmando.global.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hlmando.bffhlmando.global.enums.CommonErrorCode;
import com.hlmando.bffhlmando.global.enums.EnumErrorType;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @param <D>       Map or List or null or String
 * @param status    Http Status 코드
 * @param code      응답 코드
 * @param message   응답 메세지
 * @param timestamp 타임스탬프
 * @param data      리턴 데이터
 * @return
 */
@Getter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseDto<D> {

    private final Integer status;
    private final String code;
    private final String message;
    private final String timestamp;
    private final D data;

    @Builder
    public ResponseDto(Integer status, String code, String message, String timestamp, D data) {
        this.status = status == null ? 200 : status;
        this.code = code;
        this.message = message;
        this.timestamp = timestamp == null ? LocalDateTime.now().toString() : timestamp;
        this.data = data;
    }

    public static ResponseDto<?> success() {
        return ResponseDto.builder().code("200").message("SUCCESS").build();

    }
    
    public static ResponseDto<?> success(String data) {
        return ResponseDto.builder().code("200").message("SUCCESS").data(data).build();

    }
    
    public static ResponseDto<?> success(Map<String, ?> data) {
        return ResponseDto.builder().code("200").message("SUCCESS").data(data).build();

    }

	public static ResponseDto<?> success(List<HashMap<String, String>> dataMap) {
		return ResponseDto.builder().code("200").message("SUCCESS").data(dataMap).build();
	}

    public static<D> ResponseDto<?> success(D data) {
        return ResponseDto.builder().code("200").message("SUCCESS").data(data).build();
    }

    public static ResponseDto<?> failed200OK(String code, String message) {
        return ResponseDto.builder()
                .code(code)
                .message(message)
                .build();
    }

    public static<D> ResponseDto<?> failed200OK(String code, String message, D data) {
        return ResponseDto.builder()
                .code(code)
                .message(message)
                .data(data)
                .build();
    }
    public static ResponseDto<?> error(EnumErrorType errorCode) {
        return ResponseDto.builder()
                .status(errorCode.getStatus())
                .code(errorCode.getCode())
                .message(errorCode.getDescription())
                .build();
    }
    public static ResponseDto<?> error(Exception e, EnumErrorType errorCode) {
        return ResponseDto.builder()
                .status(errorCode.getStatus())
                .code(errorCode.getCode())
                .message(errorCode.getDescription())
                .build(); // 예외 상세 내용은 응답에 담지 않는다 (서버 로그로만 확인)
    }

}