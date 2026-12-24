/* 登录页逻辑 */

const loginForm = $('loginForm');
const loginBtn = $('loginBtn');
const loginHint = $('loginHint');

loginForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const username = $('username').value.trim();
    const password = $('password').value;
    if (!username || !password) {
        setHint(loginHint, '请输入账号和密码', 'err');
        return;
    }

    loginBtn.disabled = true;
    loginBtn.textContent = '登录中…';
    try {
        const data = await apiPost('api/login', {username: username, password: password});
        if (!data.ok) {
            setHint(loginHint, data.message || '登录失败', 'err');
            return;
        }
        window.location.replace(data.user.role === 'TEACHER' ? 'teacher.html' : 'student.html');
    } catch (e) {
        setHint(loginHint, '无法连接服务器，请确认 Tomcat 已启动', 'err');
    } finally {
        loginBtn.disabled = false;
        loginBtn.textContent = '登录';
    }
});

/* 已登录用户直接进入各自首页 */
apiGet('api/me').then((data) => {
    if (data.loggedIn) {
        window.location.replace(data.user.role === 'TEACHER' ? 'teacher.html' : 'student.html');
    }
}).catch(() => {
});
