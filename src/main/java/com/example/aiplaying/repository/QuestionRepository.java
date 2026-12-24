package com.example.aiplaying.repository;

import com.example.aiplaying.model.Question;

import java.util.List;

/**
 * 题库数据源抽象，便于替换题库实现或在测试中使用替身。
 */
public interface QuestionRepository {

    /**
     * 返回全部题套，每套是一组题目。
     */
    List<List<Question>> findAllSets();
}
