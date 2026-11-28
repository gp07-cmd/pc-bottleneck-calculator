package com.bottleneckcalc.service;

import com.bottleneckcalc.domain.Component;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataParserService {
    private List<Component> cpus = new ArrayList<>();
    private List<Component> gpus = new ArrayList<>();
    private int maxCpuScore = 1;
    private int maxGpuScore = 1;

    @PostConstruct
    public void init() {
        cpus = parseCSV(new ClassPathResource("cpu_clean.csv"), "CPU");
        gpus = parseCSV(new ClassPathResource("gpu_clean.csv"), "GPU");

        maxCpuScore = cpus.stream().mapToInt(Component::getPerformanceScore).max().orElse(1);
        maxGpuScore = gpus.stream().mapToInt(Component::getPerformanceScore).max().orElse(1);
    }

    private List<Component> parseCSV(ClassPathResource resource, String category) {
        List<Component> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; }
                String[] values = line.split(",");
                if (values.length < 3) continue;
                String name = values[0].trim();
                
                int scoreIndex = category.equals("CPU") ? 2 : 1;
                try {
                    int score = Integer.parseInt(values[scoreIndex].trim());
                    list.add(new Component(name, category, score));
                } catch (NumberFormatException e) {
                    // Ignore entries without numerical score
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse " + category + " csv dataset: " + e.getMessage());
        }
        return list;
    }

    public List<Component> getCpus() { return cpus; }
    public List<Component> getGpus() { return gpus; }
    public int getMaxCpuScore() { return maxCpuScore; }
    public int getMaxGpuScore() { return maxGpuScore; }
}
