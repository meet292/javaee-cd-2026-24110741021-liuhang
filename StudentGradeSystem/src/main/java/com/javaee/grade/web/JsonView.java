package com.javaee.grade.web;

import com.javaee.grade.model.ClassStats;
import com.javaee.grade.model.Student;
import com.javaee.grade.model.SubjectStat;
import com.javaee.grade.service.GradeService;
import com.javaee.grade.util.Json;

import java.util.Map;

/**
 * 把模型对象拼装成 JSON 片段，供各 Servlet 复用。
 */
public final class JsonView {

    private JsonView() {
    }

    public static String student(Student student) {
        StringBuilder scores = new StringBuilder("{");
        int index = 0;
        for (Map.Entry<String, Double> entry : student.getScores().entrySet()) {
            if (index++ > 0) {
                scores.append(',');
            }
            scores.append(Json.field(entry.getKey(), entry.getValue()));
        }
        scores.append('}');

        return "{" + Json.field("id", student.getId()) + ","
                + Json.field("name", student.getName()) + ","
                + Json.field("className", student.getClassName()) + ","
                + "\"scores\":" + scores + ","
                + Json.field("total", student.getTotal()) + ","
                + Json.field("average", student.getAverage()) + ","
                + "\"passCount\":" + student.getPassCount(GradeService.PASS_LINE)
                + "}";
    }

    public static String subjects(ClassStats stats) {
        StringBuilder json = new StringBuilder("[");
        int index = 0;
        for (SubjectStat stat : stats.getSubjects()) {
            if (index++ > 0) {
                json.append(',');
            }
            json.append("{")
                    .append(Json.field("name", stat.getSubject())).append(',')
                    .append("\"count\":").append(stat.getCount()).append(',')
                    .append(Json.field("average", stat.getAverage())).append(',')
                    .append("\"pass\":").append(stat.getPassCount()).append(',')
                    .append(Json.field("passRate", stat.getPassRate()))
                    .append('}');
        }
        return json.append(']').toString();
    }

    public static String overall(ClassStats stats) {
        return "{" + "\"studentCount\":" + stats.getStudentCount() + ","
                + "\"totalCount\":" + stats.getTotalCount() + ","
                + Json.field("average", stats.getOverallAverage()) + ","
                + "\"pass\":" + stats.getPassCount() + ","
                + Json.field("passRate", stats.getOverallPassRate()) + ","
                + Json.field("passLine", GradeService.PASS_LINE)
                + "}";
    }
}
