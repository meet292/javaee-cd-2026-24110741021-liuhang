/* 学生成绩查询逻辑 */

const hint = $('rankHint');

async function loadProfile() {
    const data = await apiGet('api/student/profile');
    if (!data.ok) {
        $('compareBody').innerHTML = '<tr><td colspan="5" class="muted">'
            + escapeHtml(data.message || '成绩加载失败') + '</td></tr>';
        return;
    }

    const student = data.student;
    $('myId').textContent = student.id;
    $('myName').textContent = student.name;
    $('myTotal').textContent = formatNumber(student.total);
    $('myAverage').textContent = formatNumber(student.average);
    $('classInfo').textContent = student.className + ' · 成绩由任课教师录入';

    renderScoreCards(data.subjects);
    renderCompare(data.subjects, data.classStats.subjects);

    const rank = data.rank;
    hint.textContent = '总分班级排名 ' + rank.position + ' / ' + rank.total;
    hint.style.color = rank.position <= Math.ceil(rank.total / 2) ? 'var(--accent-dark)' : '';
}

function renderScoreCards(subjects) {
    $('scoreGrid').innerHTML = subjects.map((subject) => {
        const scored = subject.scored;
        const value = scored ? formatNumber(subject.score) : '待录入';
        const valueClass = !scored ? ' pending' : (subject.pass ? '' : ' low');
        const badge = scored
            ? '<span class="badge ' + (subject.pass ? 'pass' : 'fail') + '">'
                + (subject.pass ? '及格' : '不及格') + '</span>'
            : '<span class="badge">待录入</span>';
        return '<div class="score-box">'
            + '<div class="cap">' + escapeHtml(subject.name) + '</div>'
            + '<div class="val' + valueClass + '">' + value + '</div>'
            + badge
            + '</div>';
    }).join('');
}

function renderCompare(mine, classSubjects) {
    const byName = {};
    classSubjects.forEach((item) => {
        byName[item.name] = item;
    });

    $('compareBody').innerHTML = mine.map((subject) => {
        const stat = byName[subject.name] || {average: 0, passRate: 0, count: 0};
        const myScore = subject.scored ? formatNumber(subject.score) : '<span class="muted">未录入</span>';
        const passCell = subject.scored
            ? '<span class="badge ' + (subject.pass ? 'pass' : 'fail') + '">'
                + (subject.pass ? '及格' : '不及格') + '</span>'
            : '<span class="muted">-</span>';
        const classAverage = stat.count === 0 ? '<span class="muted">暂无</span>' : formatNumber(stat.average);
        const classRate = stat.count === 0 ? '<span class="muted">暂无</span>' : formatNumber(stat.passRate) + '%';
        return '<tr>'
            + '<td>' + escapeHtml(subject.name) + '</td>'
            + '<td>' + myScore + '</td>'
            + '<td>' + passCell + '</td>'
            + '<td>' + classAverage + '</td>'
            + '<td>' + classRate + '</td>'
            + '</tr>';
    }).join('');
}

(async function init() {
    const user = await bindUserBar();
    if (!user) {
        return;
    }
    try {
        await loadProfile();
    } catch (e) {
        $('compareBody').innerHTML = '<tr><td colspan="5" class="muted">'
            + '无法连接服务器，请确认 Tomcat 已启动</td></tr>';
    }
})();
