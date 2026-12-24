package com.example.aiplaying.controller;

import com.example.aiplaying.dto.StartResponse;
import com.example.aiplaying.dto.SubmitRequest;
import com.example.aiplaying.dto.SubmitResponse;
import com.example.aiplaying.exception.QuizNotStartedException;
import com.example.aiplaying.model.QuizSession;
import com.example.aiplaying.service.QuizService;
import com.example.aiplaying.service.QuizSessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;
    private final QuizSessionService quizSessionService;

    public QuizController(QuizService quizService, QuizSessionService quizSessionService) {
        this.quizService = quizService;
        this.quizSessionService = quizSessionService;
    }

    /**
     * 开始一次答题：随机抽取一套题，并打乱每道题的选项顺序。
     */
    @PostMapping("/start")
    public StartResponse start(HttpSession session) {
        QuizSession next = quizService.startNewSet(quizSessionService.current(session));
        quizSessionService.save(session, next);
        return new StartResponse(quizService.toViews(next.currentSet()));
    }

    /**
     * 提交答卷：返回分数、是否通过以及错题解析。
     */
    @PostMapping("/submit")
    public SubmitResponse submit(@RequestBody SubmitRequest request, HttpSession session) {
        QuizSession current = quizSessionService.current(session);
        if (!current.hasCurrentSet()) {
            throw new QuizNotStartedException();
        }
        SubmitResponse response = quizService.grade(current.currentSet(), request.answers());
        quizSessionService.save(session, current.withPassed(response.passed()));
        return response;
    }
}
