package com.example.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/**
 * 全局异常处理器
 * 统一捕获并格式化所有 Controller 层抛出的异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleBusinessException(BusinessException e) {
        log.warn("[BusinessException] {}", e.getMessage());
        return errorResponse(e.getCode(), e.getMessage());
    }

    /**
     * AI 服务调用异常（余额不足等）
     */
    @ExceptionHandler(NonTransientAiException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handleNonTransientAiException(NonTransientAiException e) {
        String message = e.getMessage();
        if (message != null && message.contains("Insufficient Balance")) {
            message = "账户余额不足，请充值后重试";
        } else {
            message = "AI 服务调用失败：" + message;
        }
        log.error("[NonTransientAiException] {}", e.getMessage());
        return errorResponse(503, message);
    }

    /**
     * 非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("[IllegalArgumentException] {}", e.getMessage());
        return errorResponse(400, "参数错误：" + e.getMessage());
    }

    /**
     * 其他未捕获异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleException(Exception e) {
        log.error("[UnhandledException] {}", e.getMessage(), e);
        return errorResponse(500, "服务器内部错误，请稍后重试");
    }

    private Map<String, Object> errorResponse(int code, String message) {
        return Map.of(
                "success", false,
                "error", message,
                "code", code,
                "timestamp", Instant.now().toEpochMilli()
        );
    }
}
