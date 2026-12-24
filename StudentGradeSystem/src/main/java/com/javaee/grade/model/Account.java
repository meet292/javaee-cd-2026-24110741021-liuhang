package com.javaee.grade.model;

/**
 * 登录账号，学生账号额外关联一个学号。
 */
public class Account {

    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    private final String username;
    private final String password;
    private final String role;
    private final String displayName;
    private final String studentId;

    public Account(String username, String password, String role, String displayName, String studentId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.displayName = displayName;
        this.studentId = studentId;
    }

    public String getUsername() {
        return username;
    }

    /** 数据库中的 SHA-256 摘要，仅用于校验，不对外输出。 */
    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getStudentId() {
        return studentId;
    }

    public boolean isTeacher() {
        return ROLE_TEACHER.equals(role);
    }

    public boolean isStudent() {
        return ROLE_STUDENT.equals(role);
    }
}
