package com.bhuvesh.ratelimiter.adaptive;

import com.bhuvesh.ratelimiter.ratelimit.ConfigurationResolver;
import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class AdaptiveRateLimitEngine {
    
    private final TrafficPatternAnalyzer trafficAnalyzer;
    private final SystemMetricsCollector metricsCollector;
    private final UserBehaviorModeler behaviorModeler;
    private final AnomalyDetector anomalyDetector;
    private final AdaptiveMLModel adaptiveModel;
    private final ConfigurationResolver configurationResolver;
    
    private final Map<String, AdaptedLimits> adaptedLimits = new ConcurrentHashMap<>();
    private final Map<String, AdaptationOverride> manualOverrides = new ConcurrentHashMap<>();
    private final Set<String> trackedKeys = ConcurrentHashMap.newKeySet();
    
    @Value("${ratelimiter.adaptive.enabled:true}")
    private boolean enabled;
    @Value("${ratelimiter.adaptive.min-confidence-threshold:0.7}")
    private double minConfidenceThreshold;
    @Value("${ratelimiter.adaptive.max-adjustment-factor:2.0}")
    private double maxAdjustmentFactor;
    @Value("${ratelimiter.adaptive.min-capacity:10}")
    private int minCapacity;
    @Value("${ratelimiter.adaptive.max-capacity:100000}")
    private int maxCapacity;
    
    public AdaptiveRateLimitEngine(
            TrafficPatternAnalyzer trafficAnalyzer,
            SystemMetricsCollector metricsCollector,
            UserBehaviorModeler behaviorModeler,
            AnomalyDetector anomalyDetector,
            AdaptiveMLModel adaptiveModel,
            ConfigurationResolver configurationResolver) {
        this.trafficAnalyzer = trafficAnalyzer;
        this.metricsCollector = metricsCollector;
        this.behaviorModeler = behaviorModeler;
        this.anomalyDetector = anomalyDetector;
        this.adaptiveModel = adaptiveModel;
        this.configurationResolver = configurationResolver;
    }
    
    @Scheduled(fixedRateString = "${ratelimiter.adaptive.evaluation-interval-ms:300000}")
    public void evaluateAdaptations() {
        if (!enabled) return;
        
        Set<String> activeKeys = getActiveKeys();
        int adaptedCount = 0;
        
        for (String key : activeKeys) {
            try {
                AdaptationDecision decision = generateAdaptationDecision(key);
                if (decision.isShouldAdapt() && decision.getConfidence() >= minConfidenceThreshold) {
                    applyAdaptation(key, decision);
                    adaptedCount++;
                }
            } catch (Exception e) {
                log.error("Error evaluating adaptation for key: {}", key, e);
            }
        }
        
        if (adaptedCount > 0) log.info("Adaptive evaluation completed - adapted {} keys", adaptedCount);
    }
    
    private AdaptationDecision generateAdaptationDecision(String key) {
        if (manualOverrides.containsKey(key)) {
            return AdaptationDecision.builder()
                .shouldAdapt(false)
                .confidence(1.0)
                .reasoning(Map.of("decision", "Manual override active"))
                .build();
        }
        
        RateLimitConfig currentConfig = configurationResolver.resolveConfig(key);
        return adaptiveModel.predict(
            trafficAnalyzer.analyzePattern(key),
            metricsCollector.getCurrentHealth(),
            behaviorModeler.getCurrentBehavior(key),
            anomalyDetector.detectAnomalies(key),
            currentConfig.getCapacity(),
            currentConfig.getRefillRate()
        );
    }
    
    private void applyAdaptation(String key, AdaptationDecision decision) {
        RateLimitConfig originalConfig = configurationResolver.resolveConfig(key);
        int newCapacity = enforceConstraints(decision.getRecommendedCapacity(), originalConfig.getCapacity());
        int newRefillRate = enforceConstraints(decision.getRecommendedRefillRate(), originalConfig.getRefillRate());
        
        adaptedLimits.put(key, new AdaptedLimits(
            originalConfig.getCapacity(), originalConfig.getRefillRate(),
            newCapacity, newRefillRate, Instant.now(), decision.getReasoning(), decision.getConfidence()
        ));
        
        log.info("Adapted key {}: capacity {} -> {}, refill {} -> {}", 
            key, originalConfig.getCapacity(), newCapacity, originalConfig.getRefillRate(), newRefillRate);
    }
    
    private int enforceConstraints(int recommended, int original) {
        int constrained = Math.max(minCapacity, Math.min(maxCapacity, recommended));
        int maxAllowed = (int) (original * maxAdjustmentFactor);
        int minAllowed = (int) (original / maxAdjustmentFactor);
        return Math.max(minAllowed, Math.min(maxAllowed, constrained));
    }
    
    private Set<String> getActiveKeys() {
        Set<String> keys = new java.util.HashSet<>(trackedKeys);
        keys.addAll(adaptedLimits.keySet());
        keys.addAll(manualOverrides.keySet());
        return keys;
    }
    
    public AdaptiveStatusInfo getStatus(String key) {
        AdaptedLimits adapted = adaptedLimits.get(key);
        RateLimitConfig config = configurationResolver.resolveConfig(key);
        
        if (adapted == null) {
            return new AdaptiveStatusInfo("STATIC", 0.0, 
                config.getCapacity(), config.getRefillRate(), 
                config.getCapacity(), config.getRefillRate(), new HashMap<>());
        }
        
        return new AdaptiveStatusInfo("ADAPTIVE", adapted.confidence, 
            adapted.originalCapacity, adapted.originalRefillRate, 
            adapted.adaptedCapacity, adapted.adaptedRefillRate, adapted.reasoning);
    }

    public void setOverride(String key, AdaptationOverride override) {
        manualOverrides.put(key, override);
    }

    public void removeOverride(String key) {
        manualOverrides.remove(key);
    }
    
    public AdaptedLimits getAdaptedLimits(String key) { return adaptedLimits.get(key); }
    
    public void recordTrafficEvent(String key, int tokens, boolean allowed) {
        if (!enabled) return;
        trackedKeys.add(key);
        trafficAnalyzer.recordTrafficEvent(key, tokens, allowed);
        behaviorModeler.recordRequest(key, tokens, allowed);
        anomalyDetector.recordTrafficRate(key, tokens);
    }

    public record AdaptiveStatusInfo(String mode, double confidence, 
                                    int originalCapacity, int originalRefillRate,
                                    int currentCapacity, int currentRefillRate,
                                    Map<String, String> reasoning) {}

    public record AdaptedLimits(int originalCapacity, int originalRefillRate, 
                               int adaptedCapacity, int adaptedRefillRate,
                               Instant timestamp, Map<String, String> reasoning, double confidence) {}
    
    public record AdaptationOverride(int capacity, int refillRate, String reason) {}
}
