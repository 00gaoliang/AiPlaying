package com.example.aiplaying.model;

import java.util.List;

/**
 * 一次登录会话中的答题状态。
 *
 * @param currentSet       当前正在作答的一套题（选项已打乱），为空表示尚未开始
 * @param recentSetIndices 最近抽到的套下标窗口，保证最近三次抽到的套互不重复
 * @param usedSetIndices   本轮已经抽过的套下标
 * @param passed           当前是否已通过测验
 */
public record QuizSession(
        List<Question> currentSet,
        List<Integer> recentSetIndices,
        List<Integer> usedSetIndices,
        boolean passed
) {

    public static QuizSession empty() {
        return new QuizSession(List.of(), List.of(), List.of(), false);
    }

    public boolean hasCurrentSet() {
        return !currentSet.isEmpty();
    }

    public QuizSession withPassed(boolean passed) {
        return new QuizSession(currentSet, recentSetIndices, usedSetIndices, passed);
    }
}
