-- 初始化数据脚本：5 名学生、15 条成绩、6 个账号
-- 执行：mysql -uroot -p < db/data.sql （须先执行 db/schema.sql）

USE student_grade_system;

INSERT INTO student (id, name, class_name) VALUES
    ('A001', '张三', '4A班'),
    ('A002', '李四', '4A班'),
    ('A003', '王五', '4A班'),
    ('A004', '赵六', '4A班'),
    ('A005', '孙七', '4A班');

INSERT INTO score (student_id, subject, score, updated_by, updated_at) VALUES
    ('A001', '语文', 88.00, '系统初始化', NOW()),
    ('A001', '数学', 95.00, '系统初始化', NOW()),
    ('A001', '英语', 79.00, '系统初始化', NOW()),
    ('A002', '语文', 76.00, '系统初始化', NOW()),
    ('A002', '数学', 58.00, '系统初始化', NOW()),
    ('A002', '英语', 82.00, '系统初始化', NOW()),
    ('A003', '语文', 91.00, '系统初始化', NOW()),
    ('A003', '数学', 87.00, '系统初始化', NOW()),
    ('A003', '英语', 93.00, '系统初始化', NOW()),
    ('A004', '语文', 65.00, '系统初始化', NOW()),
    ('A004', '数学', 72.00, '系统初始化', NOW()),
    ('A004', '英语', 55.00, '系统初始化', NOW()),
    ('A005', '语文', 59.00, '系统初始化', NOW()),
    ('A005', '数学', 48.00, '系统初始化', NOW()),
    ('A005', '英语', 61.00, '系统初始化', NOW());

-- 教师账号：teacher / 123456
-- 学生账号：学号 / 123456（A001 ~ A005）
INSERT INTO account (username, password, role, display_name, student_id) VALUES
    ('teacher', SHA2('123456', 256), 'TEACHER', '李老师', NULL),
    ('A001', SHA2('123456', 256), 'STUDENT', '张三', 'A001'),
    ('A002', SHA2('123456', 256), 'STUDENT', '李四', 'A002'),
    ('A003', SHA2('123456', 256), 'STUDENT', '王五', 'A003'),
    ('A004', SHA2('123456', 256), 'STUDENT', '赵六', 'A004'),
    ('A005', SHA2('123456', 256), 'STUDENT', '孙七', 'A005');
