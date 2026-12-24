package com.example.aiplaying.controller;

import com.example.aiplaying.dto.LoginRequest;
import com.example.aiplaying.dto.MeResponse;
import com.example.aiplaying.dto.MessageResponse;
import com.example.aiplaying.exception.UnauthorizedException;
import com.example.aiplaying.service.AuthService;
import com.example.aiplaying.service.QuizSessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final QuizSessionService quizSessionService;

    public AuthController(AuthService authService, QuizSessionService quizSessionService) {
        this.authService = authService;
        this.quizSessionService = quizSessionService;
    }

    @PostMapping("/login")
    public MessageResponse login(@RequestBody LoginRequest request, HttpSession session) {
        if (!authService.authenticate(request.username(), request.password())) {
            throw new UnauthorizedException("用户名或密码错误");
        }
        quizSessionService.login(session, request.username());
        return new MessageResponse("登录成功");
    }

    @PostMapping("/logout")
    public MessageResponse logout(HttpSession session) {
        quizSessionService.logout(session);
        return new MessageResponse("已退出登录");
    }

    @GetMapping("/me")
    public MeResponse me(HttpSession session) {
        return new MeResponse(
                quizSessionService.isLoggedIn(session),
                quizSessionService.username(session),
                quizSessionService.isPassed(session)
        );
    }
}
