package com.example.aiplaying.exception;

import org.springframework.http.HttpStatus;

/**
 * 业务异常基类，携带需要返回给客户端的 HTTP 状态码与提示信息。
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
