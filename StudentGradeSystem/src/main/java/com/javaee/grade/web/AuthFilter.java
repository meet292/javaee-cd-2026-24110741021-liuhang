package com.javaee.grade.web;

import com.javaee.grade.model.Account;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与角色校验过滤器：
 * 未登录访问页面跳转登录页，访问接口返回 401；
 * 角色不匹配时接口返回 403，页面跳转回自己的首页。
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpRequest.setCharacterEncoding("UTF-8");

        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        if (path.isEmpty()) {
            path = "/";
        }

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        Account user = currentUser(httpRequest);
        if (user == null) {
            if (path.startsWith("/api/")) {
                writeJson(httpResponse, 401, "{\"ok\":false,\"message\":\"请先登录\"}");
            } else {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.html");
            }
            return;
        }

        boolean denied = (needsTeacher(path) && !user.isTeacher())
                || (needsStudent(path) && !user.isStudent());
        if (denied) {
            if (path.startsWith("/api/")) {
                writeJson(httpResponse, 403, "{\"ok\":false,\"message\":\"当前账号无权访问该功能\"}");
            } else {
                httpResponse.sendRedirect(httpRequest.getContextPath()
                        + (user.isTeacher() ? "/teacher.html" : "/student.html"));
            }
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private boolean isPublic(String path) {
        if ("/".equals(path) || "/index.html".equals(path) || "/login.html".equals(path)
                || "/favicon.ico".equals(path)) {
            return true;
        }
        if (path.startsWith("/css/") || path.startsWith("/js/")) {
            return true;
        }
        return "/api/login".equals(path) || "/api/logout".equals(path) || "/api/me".equals(path);
    }

    private boolean needsTeacher(String path) {
        return path.startsWith("/api/teacher/") || "/teacher.html".equals(path);
    }

    private boolean needsStudent(String path) {
        return path.startsWith("/api/student/") || "/student.html".equals(path);
    }

    private Account currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Account) session.getAttribute(BaseServlet.SESSION_USER);
    }

    private void writeJson(HttpServletResponse response, int status, String body) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(status);
        response.getWriter().write(body);
    }
}
