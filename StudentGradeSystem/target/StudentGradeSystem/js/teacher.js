/* 教师工作台逻辑 */

const SUBJECTS = [
    {key: 'chinese', name: '语文', input: 'chinese'},
    {key: 'math', name: '数学', input: 'math'},
    {key: 'english', name: '英语', input: 'english'}
];

const scoreForm = $('scoreForm');
const formHint = $('formHint');

/* ---------- 统计 ---------- */

async function loadStats() {
    try {
        const data = await apiGet('api/teacher/stats');
        if (!data.ok) {
            return;
        }
        $('cardStudents').textContent = data.overall.studentCount;
        $('cardAverage').textContent = formatNumber(data.overall.average);
        $('cardPassRate').textContent = formatNumber(data.overall.passRate);
        $('cardScores').textContent = data.overall.totalCount;

        $('subjectBody').innerHTML = data.subjects.map((item) =>
            '<tr><td>' + escapeHtml(item.name) + '</td>'
            + '<td>' + (item.count === 0 ? '<span class="muted">暂无数据</span>' : formatNumber(item.average)) + '</td>'
            + '<td>' + item.pass + ' / ' + item.count + '</td>'
            + '<td>' + (item.count === 0 ? '<span class="muted">暂无数据</span>'
                : formatNumber(item.passRate) + '%') + '</td></tr>').join('');
    } catch (e) {
        $('subjectBody').innerHTML = '<tr><td colspan="4" class="muted">统计数据加载失败</td></tr>';
    }
}

/* ---------- 名单 ---------- */

async function loadStudents(keyword) {
    try {
        const url = 'api/teacher/students' + (keyword ? '?keyword=' + encodeURIComponent(keyword) : '');
        const data = await apiGet(url);
        if (!data.ok) {
            return;
        }
        renderStudents(data.students);
    } catch (e) {
        $('studentBody').innerHTML = '<tr><td colspan="9" class="muted">名单加载失败，请确认服务已启动</td></tr>';
    }
}

function renderStudents(students) {
    $('listCount').textContent = '共 ' + students.length + ' 人';
    if (students.length === 0) {
        $('studentBody').innerHTML = '<tr><td colspan="9"><div class="empty">没有匹配的学生</div></td></tr>';
        return;
    }
    $('studentBody').innerHTML = students.map((student) => {
        const cells = SUBJECTS.map((subject) => {
            const value = student.scores[subject.name];
            if (value === undefined || value === null) {
                return '<td class="muted">-</td>';
            }
            const badge = value < 60 ? 'fail' : 'pass';
            return '<td><span class="badge ' + badge + '">' + formatNumber(value) + '</span></td>';
        }).join('');
        return '<tr>'
            + '<td>' + escapeHtml(student.id) + '</td>'
            + '<td>' + escapeHtml(student.name) + '</td>'
            + '<td>' + escapeHtml(student.className) + '</td>'
            + cells
            + '<td>' + formatNumber(student.total) + '</td>'
            + '<td>' + formatNumber(student.average) + '</td>'
            + '<td><button class="btn ghost small" type="button" data-id="' + escapeHtml(student.id) + '">编辑</button></td>'
            + '</tr>';
    }).join('');

    $('studentBody').querySelectorAll('button[data-id]').forEach((button) => {
        button.addEventListener('click', () => fillForm(button.getAttribute('data-id'), students));
    });
}

function fillForm(id, students) {
    const student = students.filter((item) => item.id === id)[0];
    if (!student) {
        return;
    }
    $('studentId').value = student.id;
    $('name').value = student.name;
    $('className').value = student.className;
    SUBJECTS.forEach((subject) => {
        const value = student.scores[subject.name];
        $(subject.input).value = (value === undefined || value === null) ? '' : value;
    });
    setHint(formHint, '正在编辑 ' + student.name + ' 的成绩，保存后立即生效', 'ok');
    window.scrollTo({top: 0, behavior: 'smooth'});
}

function resetForm() {
    scoreForm.reset();
    $('className').value = '4A班';
    setHint(formHint, '', '');
}

/* ---------- 保存 ---------- */

scoreForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const studentId = $('studentId').value.trim();
    if (!studentId) {
        setHint(formHint, '学号不能为空', 'err');
        return;
    }

    const params = {
        studentId: studentId,
        name: $('name').value.trim(),
        className: $('className').value.trim() || '4A班'
    };
    let filled = 0;
    for (const subject of SUBJECTS) {
        const text = $(subject.input).value.trim();
        if (text === '') {
            continue;
        }
        const value = Number(text);
        if (!Number.isFinite(value) || value < 0 || value > 100) {
            setHint(formHint, subject.name + '成绩必须是 0 ~ 100 之间的数字', 'err');
            return;
        }
        params[subject.key] = value;
        filled++;
    }
    if (filled === 0) {
        setHint(formHint, '请至少填写一科成绩', 'err');
        return;
    }

    const saveBtn = $('saveBtn');
    saveBtn.disabled = true;
    saveBtn.textContent = '保存中…';
    try {
        const data = await apiPost('api/teacher/score', params);
        if (!data.ok) {
            setHint(formHint, data.message || '保存失败', 'err');
            return;
        }
        setHint(formHint, data.message || '保存成功', 'ok');
        await Promise.all([loadStudents($('keyword').value.trim()), loadStats()]);
    } catch (e) {
        setHint(formHint, '保存失败：' + e.message, 'err');
    } finally {
        saveBtn.disabled = false;
        saveBtn.textContent = '保存成绩';
    }
});

/* ---------- 事件绑定 ---------- */

$('searchBtn').addEventListener('click', () => loadStudents($('keyword').value.trim()));
$('allBtn').addEventListener('click', () => {
    $('keyword').value = '';
    loadStudents('');
});
$('keyword').addEventListener('keydown', (event) => {
    if (event.key === 'Enter') {
        event.preventDefault();
        loadStudents($('keyword').value.trim());
    }
});
$('resetBtn').addEventListener('click', resetForm);

/* ---------- 初始化 ---------- */

(async function init() {
    const user = await bindUserBar();
    if (!user) {
        return;
    }
    await Promise.all([loadStudents(''), loadStats()]);
})();
