package com.javaee.grade.web;

import com.javaee.grade.dao.DataAccessException;
import com.javaee.grade.model.Account;
import com.javaee.grade.model.ClassStats;
import com.javaee.grade.model.Student;
import com.javaee.grade.service.GradeService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端接口，映射到 /api/teacher/*，由 AuthFilter 保证只有教师可访问。
 * GET  /api/teacher/students  学生名单（支持 keyword 模糊查询）
 * GET  /api/teacher/stats     各科平均分与及格率
 * POST /api/teacher/score     录入或修改成绩
 */
public class TeacherServlet extends BaseServlet {

    private final GradeService gradeService = new GradeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(request, response);
        String path = pathOf(request);
        try {
            if ("/students".equals(path)) {
                sendStudents(request, response);
            } else if ("/stats".equals(path)) {
                sendStats(response);
            } else {
                fail(response, 404, "接口不存在");
            }
        } catch (DataAccessException e) {
            log("查询学生或统计时访问数据库失败", e);
            fail(response, 500, "数据库操作失败，请检查数据库配置后重试");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(request, response);
        String path = pathOf(request);
        if (!"/score".equals(path)) {
            fail(response, 404, "接口不存在");
            return;
        }

        Account account = currentUser(request);
        Map<String, Double> scores;
        try {
            scores = readScores(request);
        } catch (NumberFormatException e) {
            fail(response, 400, "成绩请填写数字");
            return;
        }

        try {
            Student saved = gradeService.save(
                    param(request, "studentId"),
                    param(request, "name"),
                    param(request, "className"),
                    scores,
                    account.getDisplayName());
            writeJson(response, 200, "{\"ok\":true,\"message\":\"保存成功\",\"student\":"
                    + JsonView.student(saved) + "}");
        } catch (IllegalArgumentException e) {
            fail(response, 400, e.getMessage());
        } catch (DataAccessException e) {
            log("保存成绩时访问数据库失败", e);
            fail(response, 500, "数据库操作失败，请检查数据库配置后重试");
        }
    }

    private void sendStudents(HttpServletRequest request, HttpServletResponse response)
            throws IOException, DataAccessException {
        List<Student> students = gradeService.listStudents(param(request, "keyword"));
        StringBuilder json = new StringBuilder("{\"ok\":true,\"students\":[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(JsonView.student(students.get(i)));
        }
        json.append("]}");
        writeJson(response, 200, json.toString());
    }

    private void sendStats(HttpServletResponse response) throws IOException, DataAccessException {
        ClassStats stats = GradeService.computeStats(gradeService.listStudents(""));
        writeJson(response, 200, "{\"ok\":true,\"subjects\":" + JsonView.subjects(stats)
                + ",\"overall\":" + JsonView.overall(stats) + "}");
    }

    /** 从请求中读取已填写的科目成绩，未填写的科目直接忽略。 */
    private Map<String, Double> readScores(HttpServletRequest request) {
        Map<String, Double> scores = new LinkedHashMap<String, Double>();
        for (int i = 0; i < GradeService.SUBJECT_KEYS.length; i++) {
            String text = param(request, GradeService.SUBJECT_KEYS[i]);
            if (!text.isEmpty()) {
                scores.put(GradeService.SUBJECTS[i], Double.valueOf(text));
            }
        }
        return scores;
    }

    private String pathOf(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path == null ? "" : path;
    }
}
