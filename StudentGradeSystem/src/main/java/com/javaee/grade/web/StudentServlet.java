package com.javaee.grade.web;

import com.javaee.grade.dao.DataAccessException;
import com.javaee.grade.model.Account;
import com.javaee.grade.model.ClassStats;
import com.javaee.grade.model.Student;
import com.javaee.grade.service.GradeService;
import com.javaee.grade.util.Json;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 学生端接口，映射到 /api/student/*，学生只能查看自己的成绩。
 * GET /api/student/profile  本人成绩 + 班级统计 + 排名
 */
public class StudentServlet extends BaseServlet {

    private final GradeService gradeService = new GradeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        prepare(request, response);
        String path = request.getPathInfo();
        if (!"/profile".equals(path)) {
            fail(response, 404, "接口不存在");
            return;
        }

        Account account = currentUser(request);
        if (account.getStudentId() == null || account.getStudentId().isEmpty()) {
            fail(response, 403, "该账号未关联学号，请联系教师");
            return;
        }

        try {
            Student me = gradeService.findById(account.getStudentId());
            if (me == null) {
                fail(response, 404, "未找到你的成绩记录");
                return;
            }
            List<Student> all = gradeService.listStudents("");
            ClassStats stats = GradeService.computeStats(all);

            StringBuilder subjects = new StringBuilder("[");
            for (int i = 0; i < GradeService.SUBJECTS.length; i++) {
                String subject = GradeService.SUBJECTS[i];
                Double score = me.getScore(subject);
                if (i > 0) {
                    subjects.append(',');
                }
                subjects.append("{")
                        .append(Json.field("name", subject)).append(',')
                        .append("\"scored\":").append(score != null).append(',')
                        .append(Json.field("score", score == null ? 0 : score)).append(',')
                        .append("\"pass\":").append(score != null && score >= GradeService.PASS_LINE)
                        .append('}');
            }
            subjects.append(']');

            writeJson(response, 200, "{\"ok\":true,\"student\":" + JsonView.student(me)
                    + ",\"subjects\":" + subjects
                    + ",\"classStats\":{\"subjects\":" + JsonView.subjects(stats)
                    + ",\"overall\":" + JsonView.overall(stats) + "}"
                    + ",\"rank\":" + rankOf(all, me) + "}");
        } catch (DataAccessException e) {
            log("查询个人成绩时访问数据库失败", e);
            fail(response, 500, "数据库操作失败，请检查数据库配置后重试");
        }
    }

    /** 按总分在班级内排名，返回 {"position":n,"total":n}。 */
    private String rankOf(List<Student> students, Student me) {
        int position = 1;
        for (Student student : students) {
            if (!student.getId().equals(me.getId()) && student.getTotal() > me.getTotal()) {
                position++;
            }
        }
        return "{\"position\":" + position + ",\"total\":" + students.size() + "}";
    }
}
