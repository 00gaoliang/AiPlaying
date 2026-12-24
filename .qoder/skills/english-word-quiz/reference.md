# 参考：题目示例与速查

## 完整题目示例（对照 q() 参数顺序）

```java
q(1, "Mum puts the fish on a big plate for dinner.",   // id, sentence
        "plate", "/pleɪt/", 1,                          // word, phonetic, answerIndex
        "plate 意为“盘，碟”，是可数名词，a plate of... 表示“一盘……”。",  // explanation
        "妈妈把鱼放在一个大盘子里作为晚饭。",               // translation
        "碗", "盘子，碟", "杯子", "勺子"),                // 4 个选项：正确项 "盘子，碟" 位于下标 1
```

## 典型变体示例

### 短语题（word 为多词短语）

```java
q(66, "We should save water in our daily life.",
        "save water", "/seɪv ˈwɔːtə(r)/", 0,
        "save water 意为“节约用水”，save 表示“节约”，water 表示“水”。",
        "我们应该在日常生活中节约用水。",
        "节约用水", "排放污水", "储存雨水", "过滤河水"),
```

### 构词法解析题

```java
q(12, "We can reuse old bottles to make flower pots.",
        "reuse", "/ˌriːˈjuːz/", 0,
        "reuse 意为“再利用、重新使用”，由前缀 re-（再、重新）加 use（使用）构成。",
        "我们可以再利用旧瓶子来做花盆。",
        "再利用", "扔掉", "装满", "打破"),
```

### 对话句题干

```java
q(19, "—Why are you sad? —Because I miss my friend.",
        "miss", "/mɪs/", 2,
        "miss 意为“想念”，常用于表达对朋友或家人的思念。",
        "——你为什么难过？——因为我想念我的朋友。",
        "忘记", "遇见", "想念", "帮助"),
```

### 专有名词题（首字母大写）

```java
q(96, "Teachers' Day in China is in September.",
        "September", "/sepˈtembə(r)/", 1,
        "September 意为“九月”，是一年中的第九个月，专有名词首字母要大写。",
        "中国的教师节在九月。",
        "八月", "九月", "十月", "十一月"),
```

## 去重校验命令（macOS / Linux）

在项目根目录执行，提取所有 `word` 后输出重复项（无输出即零重复）：

```bash
sed -nE 's/^ +"([^"]+)", "\/.*/\1/p' \
  src/main/java/com/example/aiplaying/service/QuestionBank.java \
  | sort | uniq -d
```

检查每题的 `word` 行是否含 `/.../` 音标与合法 answerIndex（逐条校验 `q(` 的下一行，无输出即通过）：

```bash
awk '/^[[:space:]]+q\([0-9]+/{getline w; if (w !~ /^[[:space:]]+"[^"]+", *"\/.+\/", *[0-3],/) print NR": "w}' \
  src/main/java/com/example/aiplaying/service/QuestionBank.java
```

## ID 连续性速查

```bash
grep -oE '^ +q\([0-9]+' src/main/java/com/example/aiplaying/service/QuestionBank.java \
  | grep -oE '[0-9]+' | tail -1   # 应输出 300（或最新顺延值）
```

## 音标书写要点

| 要素 | 写法 | 示例 |
|------|------|------|
| 包裹符号 | 双斜杠 | `/pleɪt/` |
| 主重音 | `ˈ` | `/ˈbəʊtl/` |
| 次重音 | `ˌ` | `/ˌriːˈjuːz/` |
| 长音 | `ː` | `/tʃuːz/` |
| 英式 r 化 | `(r)` | `/ˈkeə(r)/` |
| 多词短语 | 逐词、词间空格 | `/ˌdræɡən ˈbəʊt ˈfestɪvl/` |
