---
name: english-word-quiz
description: 维护和扩充北京五年级上学期英语单词测试题库（内容依据外研版三年级起点五年级上册 Unit 1–6），题库位于 QuestionBank.java，结构为 6 套 × 50 题四选一单词含义选择题。规定加题流程、IPA 音标格式、q() 构造参数顺序、跨套目标单词零重复与 ID 连续性校验。Use when adding, editing, deduplicating, or reviewing word quiz questions, or when the user mentions 英语单词测试、单词题、题库、加题、音标、外研版五年级、去重。
---

# 英语单词测试题库规范

## 适用范围

- 教材：外研版（三年级起点）五年级上册 Unit 1–6
- 题型：英语单词含义四选一选择题（题干为含目标词的英文例句）
- 规模：6 套 × 50 题 = 300 题，ID 1–300 全局连续
- 题库文件：`src/main/java/com/example/aiplaying/service/QuestionBank.java`

## 单元主题与词汇方向

| Unit | 主题 | 词汇方向 |
|------|------|----------|
| Unit 1 | What's on your plate? | 食物、饮料、健康饮食 |
| Unit 2 | A green life | 环保、垃圾分类、节约能源 |
| Unit 3 | Happy together | 友谊、情绪、性格 |
| Unit 4 | A better me | 目标、习惯、校园生活 |
| Unit 5 | Look into the future | 未来、太空、科技 |
| Unit 6 | Enjoy the festivals | 节日、传统食物、庆祝 |

每套题覆盖全部 6 个单元（每单元约 8–9 题，套内按 Unit 1→6 顺序排列）；套内目标单词不重复。

## 数据模型

题目定义在 `src/main/java/com/example/aiplaying/model/Question.java`：

```java
record Question(int id, String sentence, String word, String phonetic,
                List<String> options, int answerIndex, String translation, String explanation)
```

## 添加题目流程

复制清单并跟踪进度：

- [ ] Step 1：查重——确认目标单词在全库 300 题中未出现过（含短语词）
- [ ] Step 2：按单元主题编写英文例句（sentence）
- [ ] Step 3：标注英式 IPA 音标（phonetic），格式 `/.../`
- [ ] Step 4：编写 4 个中文含义选项并确定 answerIndex（0–3）
- [ ] Step 5：编写解析（explanation）与句子翻译（translation）
- [ ] Step 6：用 `q()` 写入对应 `setX()` 方法，ID 连续顺延
- [ ] Step 7：执行下方"校验清单"

### Step 2：例句写法

- 用完整、自然的英文句子，让目标词通过上下文体现含义
- 句式贴合所在单元主题（如 Unit 5 用 will 将来时，Unit 6 用节日场景）
- 对话句用破折号连接：`"—Why are you sad? —Because I miss my friend."`

### Step 3：IPA 音标规范（强制）

- 所有题目必须带音标，不能为空，统一包裹在 `/.../` 中，使用英式 IPA
- 单词：`/pleɪt/`、`/ˈbəʊtl/`、`/ˌriːˈjuːz/`
- 多词短语逐词标注、词间空格：`/seɪv ˈwɔːtə(r)/`、`/ˌdræɡən ˈbəʊt ˈfestɪvl/`
- 重音用 `ˈ`/`ˌ`，长音用 `ː`，英式卷舌音用 `(r)`，如 `/ˈkeə(r)/`

### Step 4：选项规范

- 恰好 4 个中文选项，互斥且只有 1 个正确，3 个干扰项同类语义场（食物题干扰项也是食物）
- `answerIndex` 为正确选项在选项参数中的下标（0–3），运行时选项会被打乱，题库内保持原序即可
- 选项文本尽量简短（2–6 字），避免与正确项语义重叠

### Step 5：解析与翻译规范

- `explanation` 以 `目标词 意为“……”` 开头，并补充至少一项：
  - 用法短语：`a plate of... 表示“一盘……”`
  - 词形变化：`过去式为 chose，名词形式为 choice`
  - 构词法：`由前缀 re-（再、重新）加 use（使用）构成`
  - 反义词/近义词：`反义词为 happy（开心的）`
- `translation` 给出完整的中文句子翻译；对话句用 `——` 起头逐句翻译

## q() 构造参数顺序（易错点）

```java
q(id, sentence, word, phonetic, answerIndex,
  explanation, translation,
  "选项1", "选项2", "选项3", "选项4")
```

**`q()` 的参数顺序是 explanation 在前、translation 在后**，与 `Question` record 字段顺序（translation 在前、explanation 在后）相反。写反会导致前端把解析当翻译展示。

## 跨套去重规则（强制）

1. 全库 300 题的目标单词（`word` 字段）必须零重复——包括跨套、单复数不同词形不视为同一个词也需人工确认
2. 加题前先检索：`grep -n '"目标词"' QuestionBank.java`，并跑 reference.md 中的去重命令
3. 新增整套题时：新建 `setSeven()`（ID 从 301 起，同理顺延）并在 `buildSets()` 的 `List.of(...)` 中注册

## 规模约束联动

- 每套 50 题 → 每题 2 分、满分 100；通过线 `QuizService.PASS_SCORE = 96`
- 改每套题数时必须评估通过线影响（判分按 `correctCount * 100 / total` 计算）
- 抽题机制（`QuizService.startNewSet`）排除最近 3 套，加套后自动生效，无需改代码

## 校验清单

改完题库后逐项确认：

- [ ] 目标单词全库零重复（运行 reference.md 去重命令，无输出即通过）
- [ ] 每题 phonetic 非空且形如 `/.../`
- [ ] 每题恰好 4 个选项，`answerIndex` 在 0–3 内且指向正确义项
- [ ] 每题 explanation 与 translation 未互换
- [ ] ID 全局连续（1–300 或顺延）
- [ ] 每套 50 题，覆盖 6 个单元
- [ ] `mvn test` 或 `mvn compile` 编译通过

## 参考资料

- 完整题目示例、音标要点与去重命令，见 [reference.md](reference.md)
