package com.example.aiplaying.service;

import org.springframework.stereotype.Service;

/**
 * 登录认证业务。
 */
@Service
public class AuthService {

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "admin";

    public boolean authenticate(String username, String password) {
        return VALID_USERNAME.equals(username)
                && VALID_PASSWORD.equals(password);
    }
}
