package com.bhuvesh.ratelimiter.monitoring;

import com.bhuvesh.ratelimiter.model.PerformanceBaseline;
import com.bhuvesh.ratelimiter.model.PerformanceRegressionResult;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PerformanceRegressionService {
    
    private final ObjectMapper objectMapper;
    private final String storagePath;
    
    public PerformanceRegressionService(@Value("${performance.baseline.storage.path:./target/performance-baselines.json}") String storagePath) {
        this.storagePath = storagePath;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    public void storeBaseline(PerformanceBaseline baseline) {
        try {
            List<PerformanceBaseline> all = loadBaselines();
            all.add(baseline);
            
            // Keep latest 50 per test
            List<PerformanceBaseline> trimmed = all.stream()
                .collect(Collectors.groupingBy(PerformanceBaseline::getTestName))
                .values().stream()
                .flatMap(list -> list.stream()
                    .sorted(Comparator.comparing(PerformanceBaseline::getTimestamp).reversed())
                    .limit(50))
                .collect(Collectors.toList());
            
            saveBaselines(trimmed);
        } catch (IOException e) {
            log.error("Failed to store baseline", e);
        }
    }
    
    public PerformanceRegressionResult analyzeRegression(PerformanceBaseline current, PerformanceRegressionResult.RegressionThresholds customThresholds) {
        PerformanceRegressionResult.RegressionThresholds thresholds = customThresholds != null ? customThresholds : new PerformanceRegressionResult.RegressionThresholds();
        
        try {
            List<PerformanceBaseline> history = getHistory(current.getTestName());
            if (history.isEmpty()) return new PerformanceRegressionResult(current.getTestName(), current, null);
            
            PerformanceBaseline previous = history.get(0);
            PerformanceRegressionResult result = new PerformanceRegressionResult(current.getTestName(), current, previous);
            result.setThresholds(thresholds);
            
            List<String> details = new ArrayList<>();
            boolean regression = false;
            
            double rtInc = ((current.getAverageResponseTime() - previous.getAverageResponseTime()) / previous.getAverageResponseTime()) * 100;
            if (rtInc > thresholds.getResponseTimeThreshold()) {
                regression = true;
                details.add(String.format("Response time increased by %.1f%%", rtInc));
            }
            
            result.setHasRegression(regression);
            result.setRegressionDetails(details);
            return result;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public List<PerformanceBaseline> getHistory(String testName) throws IOException {
        return loadBaselines().stream()
            .filter(b -> b.getTestName().equals(testName))
            .sorted(Comparator.comparing(PerformanceBaseline::getTimestamp).reversed())
            .collect(Collectors.toList());
    }
    
    private List<PerformanceBaseline> loadBaselines() throws IOException {
        File file = new File(storagePath);
        if (!file.exists()) return new ArrayList<>();
        return objectMapper.readValue(file, new TypeReference<List<PerformanceBaseline>>() {});
    }
    
    private void saveBaselines(List<PerformanceBaseline> baselines) throws IOException {
        File file = new File(storagePath);
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        objectMapper.writeValue(file, baselines);
    }
}
