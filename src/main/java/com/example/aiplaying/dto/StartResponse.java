package com.example.aiplaying.dto;

import java.util.List;

/**
 * 开始答题接口的响应：仅包含题目视图。
 */
public record StartResponse(List<QuestionView> questions) {
}
