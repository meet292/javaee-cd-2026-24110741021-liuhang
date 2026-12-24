package com.javaee.grade.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 学生及其各科成绩。
 */
public class Student {

    private final String id;
    private final String name;
    private final String className;
    private final Map<String, Double> scores = new LinkedHashMap<String, Double>();

    public Student(String id, String name, String className) {
        this.id = id;
        this.name = name;
        this.className = className;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getClassName() {
        return className;
    }

    public Map<String, Double> getScores() {
        return scores;
    }

    public void setScore(String subject, double score) {
        scores.put(subject, score);
    }

    public Double getScore(String subject) {
        return scores.get(subject);
    }

    public double getTotal() {
        double total = 0;
        for (Double score : scores.values()) {
            total += score;
        }
        return total;
    }

    public double getAverage() {
        return scores.isEmpty() ? 0 : getTotal() / scores.size();
    }

    public int getPassCount(double passLine) {
        int count = 0;
        for (Double score : scores.values()) {
            if (score >= passLine) {
                count++;
            }
        }
        return count;
    }
}
