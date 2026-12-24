package com.javaee.grade.model;

/**
 * 单个科目的统计结果：人数、平均分、及格人数与及格率。
 */
public class SubjectStat {

    private final String subject;
    private int count;
    private double sum;
    private int passCount;

    public SubjectStat(String subject) {
        this.subject = subject;
    }

    public void add(double score, double passLine) {
        count++;
        sum += score;
        if (score >= passLine) {
            passCount++;
        }
    }

    public String getSubject() {
        return subject;
    }

    public int getCount() {
        return count;
    }

    public int getPassCount() {
        return passCount;
    }

    public double getAverage() {
        return count == 0 ? 0 : sum / count;
    }

    public double getPassRate() {
        return count == 0 ? 0 : (double) passCount / count * 100;
    }
}
