package com.example.aiplaying.exception;

import org.springframework.http.HttpStatus;

/**
 * 尚未开始答题就提交答卷（400）。
 */
public class QuizNotStartedException extends ApiException {

    public QuizNotStartedException() {
        super(HttpStatus.BAD_REQUEST, "请先开始答题");
    }
}
