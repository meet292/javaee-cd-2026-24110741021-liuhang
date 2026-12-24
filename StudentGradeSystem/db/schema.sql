-- 建库脚本：创建数据库与三张业务表
-- 执行：mysql -uroot -p < db/schema.sql
-- 注意：脚本会删除同名表后重建，重复执行将清空已有数据。

CREATE DATABASE IF NOT EXISTS student_grade_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE student_grade_system;

DROP TABLE IF EXISTS account;
DROP TABLE IF EXISTS score;
DROP TABLE IF EXISTS student;

-- 学生基本信息表
CREATE TABLE student (
    id         VARCHAR(32) NOT NULL COMMENT '学号',
    name       VARCHAR(50) NOT NULL COMMENT '姓名',
    class_name VARCHAR(50) NOT NULL DEFAULT '4A班' COMMENT '班级',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- 成绩表：一个学生每个科目一行，主键 (student_id, subject) 保证不重复录入
CREATE TABLE score (
    student_id VARCHAR(32) NOT NULL COMMENT '学号',
    subject    VARCHAR(20) NOT NULL COMMENT '科目',
    score      DECIMAL(5, 2) NOT NULL COMMENT '成绩',
    updated_by VARCHAR(50) NOT NULL COMMENT '最近操作人',
    updated_at DATETIME    NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (student_id, subject),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id)
        REFERENCES student (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_score_range CHECK (score >= 0 AND score <= 100)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- 登录账号表：只保存 SHA-256 摘要，不保存明文密码
CREATE TABLE account (
    username     VARCHAR(32) NOT NULL COMMENT '登录账号',
    password     VARCHAR(64) NOT NULL COMMENT 'SHA-256 密码摘要',
    role         VARCHAR(16) NOT NULL COMMENT 'TEACHER / STUDENT',
    display_name VARCHAR(50) NOT NULL COMMENT '显示名称',
    student_id   VARCHAR(32) NULL COMMENT '学生账号关联的学号',
    PRIMARY KEY (username),
    CONSTRAINT fk_account_student FOREIGN KEY (student_id)
        REFERENCES student (id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
