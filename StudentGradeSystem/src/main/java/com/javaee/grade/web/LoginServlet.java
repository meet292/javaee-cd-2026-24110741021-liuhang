package com.javaee.grade.web;

import com.javaee.grade.dao.DataAccessException;
import com.javaee.grade.model.Account;
import com.javaee.grade.service.AuthService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 会话相关接口。
 * GET  /api/me      获取当前登录状态
 * POST /api/login   登录
 * POST /api/logout  退出登录
 */
public class LoginServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(request, response);
        Account account = currentUser(request);
        if (account == null) {
            writeJson(response, 200, "{\"ok\":true,\"loggedIn\":false}");
            return;
        }
        writeJson(response, 200, "{\"ok\":true,\"loggedIn\":true,\"user\":" + userJson(account) + "}");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(request, response);
        String path = request.getServletPath();
        if ("/api/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            writeJson(response, 200, "{\"ok\":true,\"message\":\"已退出登录\"}");
            return;
        }

        String username = param(request, "username");
        String password = param(request, "password");
        if (username.isEmpty() || password.isEmpty()) {
            fail(response, 400, "请输入账号和密码");
            return;
        }
        try {
            Account account = authService.login(username, password);
            if (account == null) {
                fail(response, 401, "账号或密码错误");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute(SESSION_USER, account);
            session.setMaxInactiveInterval(30 * 60);
            writeJson(response, 200, "{\"ok\":true,\"user\":" + userJson(account) + "}");
        } catch (DataAccessException e) {
            log("登录时访问数据库失败", e);
            fail(response, 500, "数据库操作失败，请检查数据库配置");
        }
    }
}
