package com.example.aiplaying.web;

import com.example.aiplaying.exception.UnauthorizedException;
import com.example.aiplaying.service.QuizSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录校验拦截器：未登录访问受保护接口时抛出 {@link UnauthorizedException}，
 * 由全局异常处理器统一返回 401 与错误响应体。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final QuizSessionService quizSessionService;

    public LoginInterceptor(QuizSessionService quizSessionService) {
        this.quizSessionService = quizSessionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!quizSessionService.isLoggedIn(request.getSession(false))) {
            throw new UnauthorizedException();
        }
        return true;
    }
}
