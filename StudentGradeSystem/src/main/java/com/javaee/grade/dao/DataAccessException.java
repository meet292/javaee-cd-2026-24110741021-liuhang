package com.javaee.grade.dao;

/**
 * 数据访问层异常，向业务层屏蔽具体 JDBC 细节。
 */
public class DataAccessException extends Exception {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
