package com.javaee.grade.service;

import com.javaee.grade.dao.DataAccessException;
import com.javaee.grade.dao.StudentDao;
import com.javaee.grade.model.ClassStats;
import com.javaee.grade.model.Student;
import com.javaee.grade.model.SubjectStat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理业务逻辑：查询、录入、统计。
 */
public class GradeService {

    /** 科目名称，与数据库 score.subject 取值一致。 */
    public static final String[] SUBJECTS = {"语文", "数学", "英语"};
    /** 前端表单字段名，使用英文避免 URL 编码问题。 */
    public static final String[] SUBJECT_KEYS = {"chinese", "math", "english"};
    /** 及格线。 */
    public static final double PASS_LINE = 60;

    private final StudentDao studentDao = new StudentDao();

    public List<Student> listStudents(String keyword) throws DataAccessException {
        return studentDao.findAll(keyword == null ? "" : keyword.trim());
    }

    public Student findById(String id) throws DataAccessException {
        return studentDao.findById(id);
    }

    /**
     * 保存成绩。学号不存在时视为新增学生，此时必须提供姓名。
     *
     * @throws IllegalArgumentException 校验不通过，message 可直接展示给用户
     */
    public Student save(String id, String name, String className,
                        Map<String, Double> scores, String operator)
            throws DataAccessException, IllegalArgumentException {
        String studentId = trim(id);
        if (studentId.isEmpty()) {
            throw new IllegalArgumentException("学号不能为空");
        }
        if (studentId.length() > 32) {
            throw new IllegalArgumentException("学号长度不能超过 32 个字符");
        }
        if (scores.isEmpty()) {
            throw new IllegalArgumentException("请至少填写一科成绩");
        }

        Student existing = studentDao.findById(studentId);
        boolean isNew = existing == null;
        String finalName;
        String finalClassName;
        if (isNew) {
            finalName = trim(name);
            finalClassName = trim(className);
            if (finalName.isEmpty()) {
                throw new IllegalArgumentException("新增学生必须填写姓名");
            }
            if (finalName.length() > 50) {
                throw new IllegalArgumentException("姓名长度不能超过 50 个字符");
            }
            if (finalClassName.isEmpty()) {
                finalClassName = "4A班";
            }
        } else {
            finalName = existing.getName();
            finalClassName = existing.getClassName();
        }
        if (finalClassName.length() > 50) {
            throw new IllegalArgumentException("班级长度不能超过 50 个字符");
        }

        for (Map.Entry<String, Double> entry : scores.entrySet()) {
            Double score = entry.getValue();
            if (score == null || score.isNaN() || score.isInfinite() || score < 0 || score > 100) {
                throw new IllegalArgumentException(entry.getKey() + "成绩必须是 0~100 之间的数字");
            }
        }

        studentDao.save(studentId, finalName, finalClassName, scores, trim(operator));
        return studentDao.findById(studentId);
    }

    /** 把学生列表汇总为班级统计。 */
    public static ClassStats computeStats(List<Student> students) {
        List<SubjectStat> stats = new ArrayList<SubjectStat>();
        for (String subject : SUBJECTS) {
            SubjectStat stat = new SubjectStat(subject);
            for (Student student : students) {
                Double score = student.getScore(subject);
                if (score != null) {
                    stat.add(score, PASS_LINE);
                }
            }
            stats.add(stat);
        }

        int totalCount = 0;
        int passCount = 0;
        double sum = 0;
        for (Student student : students) {
            for (Double score : student.getScores().values()) {
                totalCount++;
                sum += score;
                if (score >= PASS_LINE) {
                    passCount++;
                }
            }
        }
        return new ClassStats(stats, students.size(), totalCount, passCount, sum);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
