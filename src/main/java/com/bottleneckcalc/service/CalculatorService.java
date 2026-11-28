package com.bottleneckcalc.service;

import com.bottleneckcalc.domain.CalculationResult;
import com.bottleneckcalc.domain.Component;
import com.bottleneckcalc.domain.Recommendation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalculatorService {

    private final AvailabilityService availabilityService;

    @Autowired
    public CalculatorService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    public CalculationResult calculateBottleneck(Component cpu, Component gpu, int maxCpuScore, int maxGpuScore, List<Component> allCpus, List<Component> allGpus) {
        double normCpu = (double) cpu.getPerformanceScore() / maxCpuScore;
        double normGpu = (double) gpu.getPerformanceScore() / maxGpuScore;

        double difference = Math.abs(normCpu - normGpu);
        double maxNorm = Math.max(normCpu, normGpu);

        double bottleneckPercentage = (difference / maxNorm) * 100.0;

        String bottleneckType;
        String message;
        List<Recommendation> recommendations = new ArrayList<>();

        if (bottleneckPercentage < 10.0) {
            bottleneckType = "Balanced";
            message = "Your system is balanced. Neither component is heavily bottlenecking the other.";
        } else if (normCpu < normGpu) {
            bottleneckType = "CPU Bottleneck";
            
            if (bottleneckPercentage < 30.0) {
                message = "Your CPU is a bit weaker than your GPU. Upgrading your CPU will yield better performance.";
            } else {
                message = "Your CPU is much weaker than your GPU. Upgrading your CPU will yield substantially better performance.";
            }
            
            int idealCpuScore = (int) (normGpu * maxCpuScore);
            List<Component> topMatches = allCpus.stream()
                .filter(c -> c.getPerformanceScore() >= idealCpuScore)
                .sorted((c1, c2) -> Integer.compare(c1.getPerformanceScore(), c2.getPerformanceScore()))
                .limit(3)
                .collect(Collectors.toList());
            
            if (!topMatches.isEmpty()) {
                recommendations = availabilityService.generateRecommendations(topMatches);
            }
        } else {
            bottleneckType = "GPU Bottleneck";
            
            if (bottleneckPercentage < 30.0) {
                message = "Your GPU is a bit weaker than your CPU. Upgrading your GPU will yield better performance.";
            } else {
                message = "Your GPU is much weaker than your CPU. Upgrading your GPU will yield substantially better performance.";
            }
            
            int idealGpuScore = (int) (normCpu * maxGpuScore);
            List<Component> topMatches = allGpus.stream()
                .filter(c -> c.getPerformanceScore() >= idealGpuScore)
                .sorted((c1, c2) -> Integer.compare(c1.getPerformanceScore(), c2.getPerformanceScore()))
                .limit(3)
                .collect(Collectors.toList());
            
            if (!topMatches.isEmpty()) {
                recommendations = availabilityService.generateRecommendations(topMatches);
            }
        }

        return new CalculationResult(Math.round(bottleneckPercentage * 100.0) / 100.0, bottleneckType, message, recommendations);
    }
}
