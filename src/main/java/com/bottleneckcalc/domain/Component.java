package com.bottleneckcalc.domain;

public class Component {
    private String name;
    private String category;
    private int performanceScore;

    public Component(String name, String category, int performanceScore) {
        this.name = name;
        this.category = category;
        this.performanceScore = performanceScore;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getPerformanceScore() { return performanceScore; }
}
