/* 通用请求与工具函数 */

function $(id) {
    return document.getElementById(id);
}

async function apiRequest(url, options) {
    const response = await fetch(url, options);
    if (response.status === 401) {
        window.location.replace('login.html');
        throw new Error('未登录');
    }
    let data = null;
    try {
        data = await response.json();
    } catch (e) {
        data = null;
    }
    if (data === null) {
        throw new Error('服务器返回数据异常');
    }
    return data;
}

function apiGet(url) {
    return apiRequest(url);
}

function apiPost(url, params) {
    return apiRequest(url, {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
        body: new URLSearchParams(params || {}).toString()
    });
}

function escapeHtml(text) {
    return String(text === null || text === undefined ? '' : text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function formatNumber(value) {
    const number = Number(value);
    return Number.isFinite(number) ? number.toFixed(2) : '0.00';
}

function setHint(element, message, type) {
    element.textContent = message;
    element.className = 'hint ' + (type || '');
}

async function bindUserBar() {
    const data = await apiGet('api/me');
    if (!data.loggedIn) {
        window.location.replace('login.html');
        return null;
    }
    const who = $('who');
    if (who) {
        who.textContent = data.user.displayName + '（' + data.user.username + '）';
    }
    const logoutBtn = $('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            await apiPost('api/logout', {});
            window.location.replace('login.html');
        });
    }
    return data.user;
}
