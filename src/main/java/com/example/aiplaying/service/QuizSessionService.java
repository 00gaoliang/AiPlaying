package com.example.aiplaying.service;

import com.example.aiplaying.model.QuizSession;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * 统一管理会话状态：登录用户与答题会话。
 * 所有 session 属性 key 集中在此，Controller 不直接读写 session 属性。
 */
@Service
public class QuizSessionService {

    private static final String SESSION_USER = "LOGIN_USER";
    private static final String SESSION_QUIZ = "QUIZ_SESSION";

    public boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute(SESSION_USER) != null;
    }

    public String username(HttpSession session) {
        Object user = session == null ? null : session.getAttribute(SESSION_USER);
        return user == null ? "" : user.toString();
    }

    public void login(HttpSession session, String username) {
        session.setAttribute(SESSION_USER, username);
        // 重新登录时重置之前的答题状态
        session.removeAttribute(SESSION_QUIZ);
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * 读取当前答题会话，尚未开始时返回空状态。
     */
    public QuizSession current(HttpSession session) {
        Object state = session == null ? null : session.getAttribute(SESSION_QUIZ);
        if (state instanceof QuizSession quizSession) {
            return quizSession;
        }
        return QuizSession.empty();
    }

    public void save(HttpSession session, QuizSession quizSession) {
        session.setAttribute(SESSION_QUIZ, quizSession);
    }

    public boolean isPassed(HttpSession session) {
        return current(session).passed();
    }
}
