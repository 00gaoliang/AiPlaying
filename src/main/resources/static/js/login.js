const form = document.getElementById('loginForm');
const errorMsg = document.getElementById('errorMsg');

function showError(text) {
    errorMsg.textContent = text;
    errorMsg.classList.remove('hidden');
}

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    errorMsg.classList.add('hidden');

    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    if (!username || !password) {
        showError('请输入用户名和密码');
        return;
    }

    try {
        const res = await fetch('/api/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (res.ok) {
            window.location.href = '/quiz.html';
            return;
        }

        const data = await res.json().catch(() => ({}));
        showError(data.message || '登录失败，请重试');
    } catch (e) {
        showError('网络错误，请稍后重试');
    }
});
