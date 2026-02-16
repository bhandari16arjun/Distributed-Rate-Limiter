package com.bhuvesh.ratelimiter.adaptive;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AnomalyDetector {
    private final Map<String, AtomicLong> trafficRates = new ConcurrentHashMap<>();

    public void recordTrafficRate(String key, int tokens) {
        trafficRates.computeIfAbsent(key, k -> new AtomicLong(0)).addAndGet(tokens);
    }

    public AnomalyScore detectAnomalies(String key) {
        long rate = trafficRates.getOrDefault(key, new AtomicLong(0)).get();
        
        // Simple heuristic: rates above 1000 are "anomalous" for demo
        if (rate > 1000) {
            return AnomalyScore.builder()
                .isAnomaly(true)
                .severity("HIGH")
                .type("SPIKE")
                .confidence(0.8)
                .zScore(3.5)
                .build();
        }
        
        return AnomalyScore.builder().isAnomaly(false).confidence(1.0).build();
    }
}