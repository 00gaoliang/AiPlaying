package com.example.aiplaying.dto;

/**
 * 当前登录状态响应。
 */
public record MeResponse(
        boolean loggedIn,
        String username,
        boolean passed
) {
}
