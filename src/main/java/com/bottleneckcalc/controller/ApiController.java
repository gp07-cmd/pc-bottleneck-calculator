package com.bottleneckcalc.controller;

import com.bottleneckcalc.domain.CalculationResult;
import com.bottleneckcalc.domain.Component;
import com.bottleneckcalc.service.CalculatorService;
import com.bottleneckcalc.service.DataParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final DataParserService dataParserService;
    private final CalculatorService calculatorService;

    @Autowired
    public ApiController(DataParserService dataParserService, CalculatorService calculatorService) {
        this.dataParserService = dataParserService;
        this.calculatorService = calculatorService;
    }

    @GetMapping("/components")
    public ResponseEntity<Map<String, List<String>>> getComponents() {
        Map<String, List<String>> response = new HashMap<>();
        response.put("cpus", dataParserService.getCpus().stream().map(Component::getName).toList());
        response.put("gpus", dataParserService.getGpus().stream().map(Component::getName).toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/calculate")
    public ResponseEntity<CalculationResult> calculate(@RequestParam String cpu, @RequestParam String gpu) {
        Optional<Component> cpuMatch = dataParserService.getCpus().stream()
                .filter(c -> c.getName().equalsIgnoreCase(cpu)).findFirst();
        
        Optional<Component> gpuMatch = dataParserService.getGpus().stream()
                .filter(c -> c.getName().equalsIgnoreCase(gpu)).findFirst();

        if (cpuMatch.isEmpty() || gpuMatch.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        int maxCpuScore = dataParserService.getMaxCpuScore();
        int maxGpuScore = dataParserService.getMaxGpuScore();

        CalculationResult result = calculatorService.calculateBottleneck(
                cpuMatch.get(), gpuMatch.get(), maxCpuScore, maxGpuScore, 
                dataParserService.getCpus(), dataParserService.getGpus()
        );

        return ResponseEntity.ok(result);
    }
}
