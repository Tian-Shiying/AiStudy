package com.example.demo.exception;

import lombok.Getter;

/**
 * 业务异常
 * 用于表示可预期的业务逻辑错误，如参数校验失败、数据不存在等
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
    }
}
