package com.example.aiplaying.dto;

import java.util.List;

/**
 * 下发给前端的题目视图，不包含正确答案与解析。
 */
public record QuestionView(
        int id,
        String sentence,
        String word,
        String phonetic,
        List<String> options
) {
}
