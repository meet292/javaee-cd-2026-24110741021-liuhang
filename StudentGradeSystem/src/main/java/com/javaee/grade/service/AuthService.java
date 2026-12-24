package com.javaee.grade.service;

import com.javaee.grade.dao.AccountDao;
import com.javaee.grade.dao.DataAccessException;
import com.javaee.grade.model.Account;
import com.javaee.grade.util.PasswordUtil;

/**
 * 登录校验业务。
 */
public class AuthService {

    private final AccountDao accountDao = new AccountDao();

    /** 校验账号密码，成功返回账号对象，失败返回 null。 */
    public Account login(String username, String password) throws DataAccessException {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        Account account = accountDao.findByUsername(username);
        if (account == null) {
            return null;
        }
        String expected = account.getPassword();
        String actual = PasswordUtil.sha256(password);
        return expected != null && expected.equalsIgnoreCase(actual) ? account : null;
    }
}
