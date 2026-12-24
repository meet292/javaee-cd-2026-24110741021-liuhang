package com.javaee.grade.dao;

import com.javaee.grade.model.Account;
import com.javaee.grade.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 账号数据访问对象。
 */
public class AccountDao {

    public Account findByUsername(String username) throws DataAccessException {
        String sql = "SELECT username, password, role, display_name, student_id FROM account WHERE username = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new Account(
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("role"),
                        resultSet.getString("display_name"),
                        resultSet.getString("student_id"));
            }
        } catch (IllegalStateException e) {
            throw new DataAccessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new DataAccessException("查询账号失败", e);
        }
    }
}
