package com.javaee.grade.dao;

import com.javaee.grade.model.Student;
import com.javaee.grade.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生与成绩的数据访问对象。
 */
public class StudentDao {

    /** 按关键字（学号或姓名）查询学生，关键字为空时返回全部。 */
    public List<Student> findAll(String keyword) throws DataAccessException {
        StringBuilder sql = new StringBuilder(
                "SELECT s.id, s.name, s.class_name, sc.subject, sc.score "
                        + "FROM student s LEFT JOIN score sc ON s.id = sc.student_id ");
        boolean filtered = keyword != null && !keyword.isEmpty();
        if (filtered) {
            sql.append("WHERE s.id LIKE ? OR s.name LIKE ? ");
        }
        sql.append("ORDER BY s.id, sc.subject");

        Map<String, Student> studentMap = new LinkedHashMap<String, Student>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            if (filtered) {
                String like = "%" + keyword + "%";
                statement.setString(1, like);
                statement.setString(2, like);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String id = resultSet.getString("id");
                    Student student = studentMap.get(id);
                    if (student == null) {
                        student = new Student(id, resultSet.getString("name"), resultSet.getString("class_name"));
                        studentMap.put(id, student);
                    }
                    String subject = resultSet.getString("subject");
                    if (subject != null) {
                        BigDecimal score = resultSet.getBigDecimal("score");
                        student.setScore(subject, score.doubleValue());
                    }
                }
            }
            return new ArrayList<Student>(studentMap.values());
        } catch (IllegalStateException e) {
            throw new DataAccessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new DataAccessException("查询学生数据失败", e);
        }
    }

    public Student findById(String id) throws DataAccessException {
        List<Student> students = findAll(id);
        for (Student student : students) {
            if (student.getId().equals(id)) {
                return student;
            }
        }
        return null;
    }

    /** 在一个事务中保存学生基本信息与本次提交的各科成绩。 */
    public void save(String id, String name, String className,
                     Map<String, Double> scores, String operator) throws DataAccessException {
        String studentSql = "INSERT INTO student (id, name, class_name) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), class_name = VALUES(class_name)";
        String scoreSql = "INSERT INTO score (student_id, subject, score, updated_by, updated_at) "
                + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE score = VALUES(score), "
                + "updated_by = VALUES(updated_by), updated_at = VALUES(updated_at)";
        Timestamp now = Timestamp.valueOf(LocalDateTime.now().withNano(0));

        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(studentSql)) {
                    statement.setString(1, id);
                    statement.setString(2, name);
                    statement.setString(3, className);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(scoreSql)) {
                    for (Map.Entry<String, Double> entry : scores.entrySet()) {
                        statement.setString(1, id);
                        statement.setString(2, entry.getKey());
                        statement.setBigDecimal(3, BigDecimal.valueOf(entry.getValue()));
                        statement.setString(4, operator);
                        statement.setTimestamp(5, now);
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        } catch (IllegalStateException e) {
            throw new DataAccessException(e.getMessage(), e);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("保存成绩失败", e);
        }
    }
}
