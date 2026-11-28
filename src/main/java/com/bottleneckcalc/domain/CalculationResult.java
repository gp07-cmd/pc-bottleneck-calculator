package com.bottleneckcalc.domain;

import java.util.List;

public class CalculationResult {
    private double bottleneckPercentage;
    private String bottleneckType;
    private String message;
    private List<Recommendation> recommendations;

    public CalculationResult(double bottleneckPercentage, String bottleneckType, String message, List<Recommendation> recommendations) {
        this.bottleneckPercentage = bottleneckPercentage;
        this.bottleneckType = bottleneckType;
        this.message = message;
        this.recommendations = recommendations;
    }

    public double getBottleneckPercentage() { return bottleneckPercentage; }
    public String getBottleneckType() { return bottleneckType; }
    public String getMessage() { return message; }
    public List<Recommendation> getRecommendations() { return recommendations; }
}
