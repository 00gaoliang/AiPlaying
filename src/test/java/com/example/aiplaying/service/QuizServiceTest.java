package com.example.aiplaying.service;

import com.example.aiplaying.dto.AnswerItem;
import com.example.aiplaying.dto.QuestionView;
import com.example.aiplaying.dto.SubmitResponse;
import com.example.aiplaying.model.Question;
import com.example.aiplaying.model.QuizSession;
import com.example.aiplaying.repository.QuestionRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizServiceTest {

    /* ============ 抽题策略 ============ */

    @Test
    void startNewSet_任意连续三次抽题互不重复() {
        QuizService service = new QuizService(repositoryWith(6, 2));
        QuizSession session = QuizSession.empty();
        List<Integer> drawn = new ArrayList<>();

        for (int i = 0; i < 200; i++) {
            session = service.startNewSet(session);
            drawn.add(currentSetIndex(session));
            if (drawn.size() >= 3) {
                List<Integer> window = drawn.subList(drawn.size() - 3, drawn.size());
                assertEquals(3, new HashSet<>(window).size(),
                        "最近三次抽题出现重复: " + window);
            }
        }
    }

    @Test
    void startNewSet_新一轮抽题前会抽完所有套题() {
        int setCount = 6;
        QuizService service = new QuizService(repositoryWith(setCount, 1));
        QuizSession session = QuizSession.empty();
        Set<Integer> drawn = new HashSet<>();

        for (int i = 0; i < setCount; i++) {
            session = service.startNewSet(session);
            drawn.add(currentSetIndex(session));
        }

        assertEquals(setCount, drawn.size());
        assertTrue(drawn.stream().allMatch(index -> index >= 0 && index < setCount));
    }

    /* ============ 选项打乱 ============ */

    @Test
    void startNewSet_打乱选项后正确答案下标仍指向原正确选项() {
        QuestionBank bank = new QuestionBank();
        Map<Integer, Question> originals = new HashMap<>();
        for (List<Question> set : bank.findAllSets()) {
            for (Question q : set) {
                originals.put(q.id(), q);
            }
        }

        QuizService service = new QuizService(bank);
        QuizSession session = QuizSession.empty();

        for (int i = 0; i < 30; i++) {
            session = service.startNewSet(session);
            assertFalse(session.currentSet().isEmpty());
            for (Question shuffled : session.currentSet()) {
                Question original = originals.get(shuffled.id());
                assertNotNull(original, "未知题目 id: " + shuffled.id());

                // 选项集合与数量保持不变
                assertEquals(original.options().size(), shuffled.options().size());
                assertEquals(new HashSet<>(original.options()), new HashSet<>(shuffled.options()));

                // 正确下标在合法范围内，且指向原正确选项
                int answerIndex = shuffled.answerIndex();
                assertTrue(answerIndex >= 0 && answerIndex < shuffled.options().size());
                assertEquals(
                        original.options().get(original.answerIndex()),
                        shuffled.options().get(answerIndex));

                // 其余字段透传不变
                assertEquals(original.sentence(), shuffled.sentence());
                assertEquals(original.word(), shuffled.word());
                assertEquals(original.phonetic(), shuffled.phonetic());
                assertEquals(original.translation(), shuffled.translation());
                assertEquals(original.explanation(), shuffled.explanation());
            }
        }
    }

    /* ============ 判分 ============ */

    @Test
    void grade_48题正确得96分并通过() {
        QuizService service = new QuizService(repositoryWith(1, 50));
        List<Question> set = service.startNewSet(QuizSession.empty()).currentSet();

        SubmitResponse response = service.grade(set, answersFor(set, 48));

        assertEquals(96, response.score());
        assertEquals(48, response.correctCount());
        assertEquals(50, response.total());
        assertTrue(response.passed());
        assertEquals(2, response.wrongAnswers().size());
    }

    @Test
    void grade_47题正确得94分不通过() {
        QuizService service = new QuizService(repositoryWith(1, 50));
        List<Question> set = service.startNewSet(QuizSession.empty()).currentSet();

        SubmitResponse response = service.grade(set, answersFor(set, 47));

        assertEquals(94, response.score());
        assertEquals(47, response.correctCount());
        assertFalse(response.passed());
        assertEquals(3, response.wrongAnswers().size());
    }

    @Test
    void grade_未作答按错题处理并展示为未作答() {
        QuizService service = new QuizService(repositoryWith(1, 3));
        List<Question> set = service.startNewSet(QuizSession.empty()).currentSet();

        SubmitResponse response = service.grade(set, List.of());

        assertEquals(0, response.score());
        assertEquals(0, response.correctCount());
        assertEquals(3, response.wrongAnswers().size());
        response.wrongAnswers().forEach(wrong -> assertEquals("未作答", wrong.selectedOption()));
    }

    @Test
    void grade_错题解析包含正确答案与解析信息() {
        QuizService service = new QuizService(repositoryWith(1, 1));
        Question q = service.startNewSet(QuizSession.empty()).currentSet().get(0);
        int wrongIndex = (q.answerIndex() + 1) % q.options().size();

        SubmitResponse response = service.grade(List.of(q), List.of(new AnswerItem(q.id(), wrongIndex)));

        assertEquals(1, response.wrongAnswers().size());
        var wrong = response.wrongAnswers().get(0);
        assertEquals(q.id(), wrong.questionId());
        assertEquals(q.options().get(wrongIndex), wrong.selectedOption());
        assertEquals(q.options().get(q.answerIndex()), wrong.correctOption());
        assertEquals(q.translation(), wrong.translation());
        assertEquals(q.explanation(), wrong.explanation());
    }

    /* ============ 视图映射 ============ */

    @Test
    void toViews_映射题干与选项字段() {
        QuizService service = new QuizService(repositoryWith(1, 2));
        List<Question> set = service.startNewSet(QuizSession.empty()).currentSet();

        List<QuestionView> views = service.toViews(set);

        assertEquals(2, views.size());
        for (int i = 0; i < set.size(); i++) {
            Question q = set.get(i);
            QuestionView view = views.get(i);
            assertEquals(q.id(), view.id());
            assertEquals(q.sentence(), view.sentence());
            assertEquals(q.word(), view.word());
            assertEquals(q.phonetic(), view.phonetic());
            assertEquals(q.options(), view.options());
        }
    }

    /* ============ 测试辅助 ============ */

    /** 本次抽到的套下标：usedSetIndices 最后一个元素总是本次抽到的套 */
    private static int currentSetIndex(QuizSession session) {
        List<Integer> used = session.usedSetIndices();
        return used.get(used.size() - 1);
    }

    private static List<AnswerItem> answersFor(List<Question> set, int correctCount) {
        List<AnswerItem> answers = new ArrayList<>();
        for (int i = 0; i < set.size(); i++) {
            Question q = set.get(i);
            int selected = i < correctCount
                    ? q.answerIndex()
                    : (q.answerIndex() + 1) % q.options().size();
            answers.add(new AnswerItem(q.id(), selected));
        }
        return answers;
    }

    private static QuestionRepository repositoryWith(int setCount, int questionsPerSet) {
        List<List<Question>> sets = new ArrayList<>();
        int id = 1;
        for (int s = 0; s < setCount; s++) {
            List<Question> set = new ArrayList<>();
            for (int q = 0; q < questionsPerSet; q++) {
                set.add(question(id++));
            }
            sets.add(List.copyOf(set));
        }
        List<List<Question>> immutableSets = List.copyOf(sets);
        return () -> immutableSets;
    }

    private static Question question(int id) {
        return new Question(
                id,
                "Sentence " + id,
                "word" + id,
                "/wɜːd/",
                List.of("甲" + id, "乙" + id, "丙" + id, "丁" + id),
                1,
                "翻译" + id,
                "解析" + id);
    }
}
