package com.javaee.grade.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 班级整体统计：各科统计 + 全科汇总。
 */
public class ClassStats {

    private final List<SubjectStat> subjects = new ArrayList<SubjectStat>();
    private int studentCount;
    private int totalCount;
    private int passCount;
    private double sum;

    public ClassStats(List<SubjectStat> subjects, int studentCount, int totalCount, int passCount, double sum) {
        this.subjects.addAll(subjects);
        this.studentCount = studentCount;
        this.totalCount = totalCount;
        this.passCount = passCount;
        this.sum = sum;
    }

    public List<SubjectStat> getSubjects() {
        return subjects;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getPassCount() {
        return passCount;
    }

    public double getOverallAverage() {
        return totalCount == 0 ? 0 : sum / totalCount;
    }

    public double getOverallPassRate() {
        return totalCount == 0 ? 0 : (double) passCount / totalCount * 100;
    }
}
