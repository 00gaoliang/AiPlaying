package com.example.aiplaying.exception;

import org.springframework.http.HttpStatus;

/**
 * 未登录或凭证错误（401）。
 */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException() {
        super(HttpStatus.UNAUTHORIZED, "请先登录");
    }

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
