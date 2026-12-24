package com.javaee.grade.web;

import com.javaee.grade.model.Account;
import com.javaee.grade.util.Json;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 所有 JSON 接口的父类，统一编码、会话读取与输出。
 */
public abstract class BaseServlet extends HttpServlet {

    public static final String SESSION_USER = "user";

    protected void prepare(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
    }

    protected Account currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Account) session.getAttribute(SESSION_USER);
    }

    protected String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected void writeJson(HttpServletResponse response, int status, String body) throws IOException {
        response.setStatus(status);
        try (PrintWriter writer = response.getWriter()) {
            writer.write(body);
        }
    }

    protected void fail(HttpServletResponse response, int status, String message) throws IOException {
        writeJson(response, status, "{\"ok\":false,\"message\":\"" + Json.esc(message) + "\"}");
    }

    /** 账号信息的 JSON 片段，不包含密码摘要。 */
    protected String userJson(Account account) {
        return "{" + Json.field("username", account.getUsername()) + ","
                + Json.field("displayName", account.getDisplayName()) + ","
                + Json.field("role", account.getRole()) + ","
                + Json.field("studentId", account.getStudentId() == null ? "" : account.getStudentId())
                + "}";
    }
}
