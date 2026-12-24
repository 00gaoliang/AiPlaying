package com.example.aiplaying.service;

import com.example.aiplaying.dto.AnswerItem;
import com.example.aiplaying.dto.QuestionView;
import com.example.aiplaying.dto.SubmitResponse;
import com.example.aiplaying.dto.WrongItem;
import com.example.aiplaying.model.Question;
import com.example.aiplaying.model.QuizSession;
import com.example.aiplaying.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 答题核心业务：抽题策略、选项打乱、判分与错题组装。
 */
@Service
public class QuizService {

    private static final int PASS_SCORE = 96;

    /** 最近抽题窗口：保证最近三次抽到的套（题目）互不重复 */
    private static final int RECENT_SET_WINDOW = 3;

    private final List<List<Question>> questionSets;
    private final Random random = new Random();

    public QuizService(QuestionRepository questionRepository) {
        this.questionSets = questionRepository.findAllSets();
    }

    /**
     * 开始一次答题：随机抽取一套题，并打乱每道题的选项顺序。
     * 抽取时会排除最近三次已经抽过的套，保证最近三次抽题不会出现重复；
     * 同时尽量在一轮里抽完所有套题之后再开始新一轮。
     */
    public QuizSession startNewSet(QuizSession previous) {
        List<Integer> recent = previous.recentSetIndices();
        List<Integer> used = previous.usedSetIndices();

        // 候选：最近三次没有抽过，且本轮还没有用过的套
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < questionSets.size(); i++) {
            if (!recent.contains(i) && !used.contains(i)) {
                candidates.add(i);
            }
        }
        if (candidates.isEmpty()) {
            // 本轮所有套都抽过一遍：重置已用记录，但仍排除最近三次抽过的套
            used = List.of();
            for (int i = 0; i < questionSets.size(); i++) {
                if (!recent.contains(i)) {
                    candidates.add(i);
                }
            }
            if (candidates.isEmpty()) {
                for (int i = 0; i < questionSets.size(); i++) {
                    candidates.add(i);
                }
            }
        }

        int nextIndex = candidates.get(random.nextInt(candidates.size()));

        List<Integer> updatedRecent = new ArrayList<>(recent);
        updatedRecent.add(nextIndex);
        while (updatedRecent.size() > RECENT_SET_WINDOW) {
            updatedRecent.remove(0);
        }
        List<Integer> updatedUsed = new ArrayList<>(used);
        updatedUsed.add(nextIndex);

        List<Question> quizSet = questionSets.get(nextIndex).stream()
                .map(this::shuffleOptions)
                .collect(Collectors.toList());

        return new QuizSession(quizSet, List.copyOf(updatedRecent), List.copyOf(updatedUsed), false);
    }

    /**
     * 将内部题目模型映射为下发给前端的视图，不包含正确答案与解析。
     */
    public List<QuestionView> toViews(List<Question> quizSet) {
        return quizSet.stream()
                .map(q -> new QuestionView(q.id(), q.sentence(), q.word(), q.phonetic(), q.options()))
                .collect(Collectors.toList());
    }

    /**
     * 判分并组装错题解析。
     * 每题 2 分，50 题满分 100 分，低于 96 分视为未通过。
     */
    public SubmitResponse grade(List<Question> currentSet, List<AnswerItem> answers) {
        Map<Integer, Integer> answerMap = new HashMap<>();
        if (answers != null) {
            for (AnswerItem item : answers) {
                answerMap.put(item.questionId(), item.selectedIndex());
            }
        }

        int correctCount = 0;
        List<WrongItem> wrongItems = new ArrayList<>();
        for (Question q : currentSet) {
            Integer selected = answerMap.get(q.id());
            if (selected != null && selected == q.answerIndex()) {
                correctCount++;
            } else {
                String selectedText = (selected == null || selected < 0 || selected >= q.options().size())
                        ? "未作答"
                        : q.options().get(selected);
                wrongItems.add(new WrongItem(
                        q.id(), q.sentence(), q.word(), q.phonetic(), selectedText,
                        q.options().get(q.answerIndex()), q.translation(), q.explanation()));
            }
        }

        int total = currentSet.size();
        int score = total == 0 ? 0 : (int) Math.round(correctCount * 100.0 / total);
        boolean passed = score >= PASS_SCORE;
        return new SubmitResponse(score, correctCount, total, passed, wrongItems);
    }

    private Question shuffleOptions(Question q) {
        List<String> options = new ArrayList<>(q.options());
        String correctOption = q.options().get(q.answerIndex());
        Collections.shuffle(options, random);
        return new Question(
                q.id(), q.sentence(), q.word(), q.phonetic(), List.copyOf(options),
                options.indexOf(correctOption), q.translation(), q.explanation());
    }
}
