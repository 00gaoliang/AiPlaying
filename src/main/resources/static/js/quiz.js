const $ = (id) => document.getElementById(id);

const QUESTION_TIME_MS = 60 * 1000; // 每题限时 1 分钟

const state = {
    questions: [],
    answers: [],      // 每题选中的选项下标，null 表示未作答
    remainings: [],   // 每题剩余答题时间（毫秒）
    current: 0,
    timerId: null,
    timerDeadline: 0,
    submitting: false
};

const views = {
    start: $('viewStart'),
    quiz: $('viewQuiz'),
    result: $('viewResult')
};

const OPTION_LABELS = ['A', 'B', 'C', 'D'];

function showView(name) {
    Object.entries(views).forEach(([key, el]) => {
        el.classList.toggle('hidden', key !== name);
    });
}

function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, (c) => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[c]);
}

function escapeRegExp(str) {
    return String(str).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/** 将句子中被考查的单词高亮显示 */
function highlight(sentence, word) {
    const text = String(sentence);
    const re = new RegExp('\\b' + escapeRegExp(word) + '\\b', 'gi');
    let result = '';
    let lastIndex = 0;
    let match;
    while ((match = re.exec(text)) !== null) {
        result += escapeHtml(text.slice(lastIndex, match.index));
        result += `<mark>${escapeHtml(match[0])}</mark>`;
        lastIndex = match.index + match[0].length;
    }
    result += escapeHtml(text.slice(lastIndex));
    return result;
}

/* ============ 登录状态 ============ */

async function init() {
    try {
        const res = await fetch('/api/me');
        const data = await res.json();
        if (!data.loggedIn) {
            window.location.replace('/index.html');
            return;
        }
        $('userName').textContent = data.username;

        if (data.passed) {
            showPassedPanelOnly();
        } else {
            showView('start');
        }
    } catch (e) {
        window.location.replace('/index.html');
    }
}

/** 已通过测验后再次进入页面时，直接展示退出登录界面 */
function showPassedPanelOnly() {
    $('scoreBox').classList.add('hidden');
    const msg = $('resultMessage');
    msg.textContent = '您已通过测验（≥96分），可以退出登录，也可以选择再答一套题。';
    msg.className = 'result-message success';
    $('wrongSection').classList.add('hidden');
    $('retryBtn').classList.remove('hidden');
    $('logoutPanel').classList.remove('hidden');
    showView('result');
}

/* ============ 开始答题 ============ */

async function startQuiz() {
    stopTimer();
    try {
        const res = await fetch('/api/quiz/start', { method: 'POST' });
        if (res.status === 401) {
            window.location.replace('/index.html');
            return;
        }
        const data = await res.json();
        state.questions = data.questions;
        state.answers = new Array(state.questions.length).fill(null);
        state.remainings = new Array(state.questions.length).fill(QUESTION_TIME_MS);
        state.current = 0;
        state.submitting = false;

        $('scoreBox').classList.remove('hidden');
        $('wrongSection').classList.add('hidden');
        $('logoutPanel').classList.add('hidden');
        $('retryBtn').classList.add('hidden');

        showView('quiz');
        renderQuestion();
        startQuestionTimer();
    } catch (e) {
        alert('加载题目失败，请稍后重试');
    }
}

/* ============ 每题倒计时 ============ */

function stopTimer() {
    if (state.timerId !== null) {
        clearInterval(state.timerId);
        state.timerId = null;
    }
}

/** 暂停当前题的倒计时并保存剩余时间 */
function pauseTimer() {
    if (state.timerId !== null) {
        state.remainings[state.current] = Math.max(0, state.timerDeadline - Date.now());
        stopTimer();
    }
}

function formatTime(ms) {
    const totalSec = Math.ceil(ms / 1000);
    const m = Math.floor(totalSec / 60);
    const s = totalSec % 60;
    return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
}

function renderTimer() {
    const remain = state.remainings[state.current];
    const timerEl = $('timer');
    timerEl.textContent = formatTime(remain);
    timerEl.className = 'timer' + (remain <= 0 ? ' expired' : remain <= 10000 ? ' warning' : '');
}

function startQuestionTimer() {
    stopTimer();
    if (state.remainings[state.current] <= 0) {
        renderTimer();
        return;
    }
    state.timerDeadline = Date.now() + state.remainings[state.current];
    renderTimer();
    state.timerId = setInterval(() => {
        const remain = state.timerDeadline - Date.now();
        if (remain <= 0) {
            state.remainings[state.current] = 0;
            stopTimer();
            renderTimer();
            handleTimeout();
            return;
        }
        state.remainings[state.current] = remain;
        renderTimer();
    }, 200);
}

/** 本题倒计时结束：自动进入下一题，最后一题则自动提交 */
function handleTimeout() {
    if (state.submitting) {
        return;
    }
    if (state.current < state.questions.length - 1) {
        state.current++;
        renderQuestion();
        $('quizHint').textContent = '本题答题时间到，已自动进入下一题';
        $('quizHint').classList.remove('hidden');
        startQuestionTimer();
    } else {
        submitQuiz();
    }
}

/* ============ 答题渲染 ============ */

function renderQuestion() {
    const q = state.questions[state.current];
    const total = state.questions.length;

    $('qIndex').textContent = state.current + 1;
    $('qTotal').textContent = total;
    $('progressFill').style.width = `${((state.current + 1) / total) * 100}%`;

    $('sentence').innerHTML = highlight(q.sentence, q.word);
    $('questionTitle').innerHTML =
        `句中单词 “${escapeHtml(q.word)}” <span class="phonetic">${escapeHtml(q.phonetic)}</span> 的中文含义是？`;

    const expired = state.remainings[state.current] <= 0;
    const optionsEl = $('options');
    optionsEl.innerHTML = '';
    q.options.forEach((option, idx) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'option' + (state.answers[state.current] === idx ? ' selected' : '');
        btn.disabled = expired;
        btn.innerHTML =
            `<span class="option-label">${OPTION_LABELS[idx]}</span>` +
            `<span class="option-text">${escapeHtml(option)}</span>`;
        btn.addEventListener('click', () => selectOption(idx));
        optionsEl.appendChild(btn);
    });

    $('prevBtn').disabled = state.current === 0;
    $('nextBtn').textContent = state.current === total - 1 ? '提交答卷' : '下一题';
    $('quizHint').classList.add('hidden');
    renderTimer();
}

function selectOption(idx) {
    if (state.remainings[state.current] <= 0) {
        return;
    }
    state.answers[state.current] = idx;
    renderQuestion();
}

$('prevBtn').addEventListener('click', () => {
    if (state.current > 0) {
        pauseTimer();
        state.current--;
        renderQuestion();
        startQuestionTimer();
    }
});

$('nextBtn').addEventListener('click', () => {
    const expired = state.remainings[state.current] <= 0;
    if (!expired && state.answers[state.current] === null) {
        $('quizHint').textContent = '请先选择一个答案';
        $('quizHint').classList.remove('hidden');
        return;
    }
    if (state.current < state.questions.length - 1) {
        pauseTimer();
        state.current++;
        renderQuestion();
        startQuestionTimer();
    } else {
        submitQuiz();
    }
});

/* ============ 提交与结果 ============ */

async function submitQuiz() {
    if (state.submitting) {
        return;
    }
    pauseTimer();
    state.submitting = true;
    const payload = {
        answers: state.questions.map((q, i) => ({
            questionId: q.id,
            selectedIndex: state.answers[i] === null ? -1 : state.answers[i]
        }))
    };

    try {
        const res = await fetch('/api/quiz/submit', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (res.status === 401) {
            window.location.replace('/index.html');
            return;
        }
        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            state.submitting = false;
            alert(err.message || '提交失败，请重试');
            startQuestionTimer();
            return;
        }
        const data = await res.json();
        renderResult(data);
    } catch (e) {
        state.submitting = false;
        alert('提交失败，请检查网络后重试');
        startQuestionTimer();
    }
}

function renderResult(data) {
    stopTimer();
    $('scoreBox').classList.remove('hidden');
    $('scoreValue').textContent = data.score;

    const msg = $('resultMessage');
    if (data.passed) {
        msg.textContent = `共 ${data.total} 题，答对 ${data.correctCount} 题。恭喜，成绩达到要求（≥96分），可以退出登录，也可以再答一套题。`;
        msg.className = 'result-message success';
    } else {
        msg.textContent = `共 ${data.total} 题，答对 ${data.correctCount} 题。成绩低于96分，必须再答一套题。`;
        msg.className = 'result-message fail';
    }

    renderWrongList(data.wrongAnswers);

    $('retryBtn').classList.remove('hidden');
    $('logoutPanel').classList.toggle('hidden', !data.passed);

    showView('result');
}

function renderWrongList(wrongs) {
    const section = $('wrongSection');
    const list = $('wrongList');
    const title = $('wrongTitle');
    list.innerHTML = '';
    section.classList.remove('hidden');

    if (!wrongs || wrongs.length === 0) {
        title.textContent = '错题解析';
        list.innerHTML = '<p class="all-correct">全部答对，没有错题！</p>';
        return;
    }

    title.textContent = `错题解析（共 ${wrongs.length} 题）`;
    wrongs.forEach((w, i) => {
        const div = document.createElement('div');
        div.className = 'wrong-item';
        div.innerHTML = `
            <span class="wrong-index">错题 ${i + 1}</span>
            <p class="wrong-sentence">${highlight(w.sentence, w.word)}</p>
            <p class="wrong-question">题目：句中单词 “${escapeHtml(w.word)}” <span class="phonetic">${escapeHtml(w.phonetic)}</span> 的中文含义是？</p>
            <p class="wrong-your">您的答案：<span class="bad">${escapeHtml(w.selectedOption)}</span></p>
            <p class="wrong-correct">正确答案：<span class="good">${escapeHtml(w.correctOption)}</span></p>
            <p class="wrong-explanation">解析：${escapeHtml(w.explanation)}</p>
            <p class="wrong-translation">句意：${escapeHtml(w.translation)}</p>
        `;
        list.appendChild(div);
    });
}

/* ============ 退出登录 ============ */

async function logout() {
    try {
        await fetch('/api/logout', { method: 'POST' });
    } catch (e) {
        // 即使请求失败也返回登录页
    }
    window.location.replace('/index.html');
}

/* ============ 事件绑定与初始化 ============ */

$('startBtn').addEventListener('click', startQuiz);
$('retryBtn').addEventListener('click', startQuiz);
$('logoutBtn').addEventListener('click', logout);
$('logoutPanelBtn').addEventListener('click', logout);

init();
