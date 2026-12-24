package com.example.aiplaying.model;

import java.util.List;

/**
 * 一道单词含义选择题。
 *
 * @param id          题目唯一标识
 * @param sentence    题干英文句子
 * @param word        被考查的单词
 * @param phonetic    单词音标
 * @param options     四个中文含义选项
 * @param answerIndex 正确答案在 options 中的下标
 * @param translation 句子中文翻译
 * @param explanation 单词含义解析
 */
public record Question(
        int id,
        String sentence,
        String word,
        String phonetic,
        List<String> options,
        int answerIndex,
        String translation,
        String explanation
) {
}
