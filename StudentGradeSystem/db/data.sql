-- 初始化数据脚本：5 名学生、15 条成绩、6 个账号
-- 执行：mysql -uroot -p < db/data.sql （须先执行 db/schema.sql）
-- 安全提示：所有账号口令均以 SHA-256 摘要写入，脚本不包含明文口令；
--           演示口令见 README「运行步骤 → 登录账号」，仅用于本地演示与自动化测试，
--           部署到共享环境后须立即修改：
--           UPDATE account SET password = SHA2('新口令', 256) WHERE username = 'xxx';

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

-- 演示口令的 SHA-256 摘要（口令明文不出现在脚本中，见 README「登录账号」说明）；
-- 部署到共享环境后须用 UPDATE account SET password = SHA2('新口令', 256) WHERE username = 'xxx'; 立即修改
SET @demo_pwd_hash = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92';

-- 教师账号：teacher；学生账号：A001 ~ A005
INSERT INTO account (username, password, role, display_name, student_id) VALUES
    ('teacher', @demo_pwd_hash, 'TEACHER', '李老师', NULL),
    ('A001', @demo_pwd_hash, 'STUDENT', '张三', 'A001'),
    ('A002', @demo_pwd_hash, 'STUDENT', '李四', 'A002'),
    ('A003', @demo_pwd_hash, 'STUDENT', '王五', 'A003'),
    ('A004', @demo_pwd_hash, 'STUDENT', '赵六', 'A004'),
    ('A005', @demo_pwd_hash, 'STUDENT', '孙七', 'A005');
