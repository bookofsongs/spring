package com.seckill.common.exception;

import com.seckill.common.enums.ResponseCodeEnum;
import lombok.Getter;

/**
 * 业务异常类
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;
    private final String message;

    public BusinessException(ResponseCodeEnum responseCode) {
        super(responseCode.getMessage());
        this.code = responseCode.getCode();
        this.message = responseCode.getMessage();
    }

    public BusinessException(ResponseCodeEnum responseCode, String customMessage) {
        super(customMessage);
        this.code = responseCode.getCode();
        this.message = customMessage;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public static BusinessException of(ResponseCodeEnum responseCode) {
        return new BusinessException(responseCode);
    }

    public static BusinessException of(ResponseCodeEnum responseCode, String message) {
        return new BusinessException(responseCode, message);
    }
}
