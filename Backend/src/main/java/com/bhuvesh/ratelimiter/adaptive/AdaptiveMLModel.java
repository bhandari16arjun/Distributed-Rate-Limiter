package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptive ML Model for rate limit optimization.
 * Orchestrates multiple signals to make intelligent scaling decisions.
 */
@Component
@Slf4j
public class AdaptiveMLModel {
    
    /**
     * Predict adaptation decision based on multiple signals
     */
    public AdaptationDecision predict(TrafficPattern pattern, 
                                     SystemHealth health,
                                     UserBehavior behavior, 
                                     AnomalyScore anomaly,
                                     int currentCapacity,
                                     int currentRefillRate) {
        
        DecisionOutput output = makeRuleBasedDecision(pattern, health, behavior, anomaly, 
                                                      currentCapacity, currentRefillRate);
        
        Map<String, String> reasoning = generateReasoning(pattern, health, behavior, anomaly, output);
        
        return AdaptationDecision.builder()
            .shouldAdapt(output.shouldAdapt)
            .recommendedCapacity(output.capacity)
            .recommendedRefillRate(output.refillRate)
            .confidence(output.confidence)
            .reasoning(reasoning)
            .build();
    }
    
    /**
     * Make rule-based decision considering all input parameters
     */
    private DecisionOutput makeRuleBasedDecision(TrafficPattern pattern,
                                                 SystemHealth health,
                                                 UserBehavior behavior,
                                                 AnomalyScore anomaly,
                                                 int currentCapacity,
                                                 int currentRefillRate) {
        
        DecisionOutput output = new DecisionOutput();
        output.capacity = currentCapacity;
        output.refillRate = currentRefillRate;
        output.confidence = 0.7;
        output.shouldAdapt = false;
        
        // --- EMERGENCY REDUCTION ---
        
        // Case 1: System Critical Health
        if (health.getCpuUtilization() > 0.9 || health.getMemoryUtilization() > 0.9 || !health.isRedisHealthy()) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 0.5);
            output.refillRate = (int) (currentRefillRate * 0.5);
            output.confidence = 0.95;
            output.reason = "Critical system health - Emergency throttling applied";
            return output;
        }
        
        // Case 2: Critical Anomaly (Potential Attack)
        if (anomaly.isAnomaly() && "CRITICAL".equals(anomaly.getSeverity())) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 0.4);
            output.refillRate = (int) (currentRefillRate * 0.4);
            output.confidence = 0.9;
            output.reason = "Critical traffic anomaly detected - Defensive scaling applied";
            return output;
        }

        // --- PROACTIVE REDUCTION ---

        // Case 3: Increasing Trend with High Volatility during High Load
        if (health.getCpuUtilization() > 0.7 && "INCREASING".equals(pattern.getTrend().getDirection()) 
            && "HIGH".equals(pattern.getVolatility().getVolatilityLevel())) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 0.8);
            output.refillRate = (int) (currentRefillRate * 0.8);
            output.confidence = 0.8;
            output.reason = "Proactive reduction: Unstable increasing traffic under heavy load";
            return output;
        }

        // Case 4: Highly Burstive User Behavior
        if (behavior.getBurstiness() > 5.0 && health.getResponseTimeP95() > 1000) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 0.85);
            output.refillRate = (int) (currentRefillRate * 0.9);
            output.confidence = 0.75;
            output.reason = "Restricting highly burstive behavior impacting response times";
            return output;
        }

        // --- UPSCALING OPPORTUNITIES ---

        // Case 5: System Healthy with Increasing Demand
        if (health.getCpuUtilization() < 0.4 && health.getErrorRate() < 0.001 
            && "INCREASING".equals(pattern.getTrend().getDirection()) && !anomaly.isAnomaly()) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 1.5);
            output.refillRate = (int) (currentRefillRate * 1.5);
            output.confidence = 0.85;
            output.reason = "Upscaling: System has capacity to handle growing demand";
            return output;
        }

        // Case 6: Stable System with High Confidence Trend
        if (health.getCpuUtilization() < 0.6 && "STABLE".equals(pattern.getTrend().getDirection()) 
            && pattern.getConfidence() > 0.9 && !anomaly.isAnomaly()) {
            output.shouldAdapt = true;
            output.capacity = (int) (currentCapacity * 1.2);
            output.refillRate = (int) (currentRefillRate * 1.2);
            output.confidence = 0.8;
            output.reason = "Optimization: Small increase for stable high-confidence patterns";
            return output;
        }
        
        output.reason = "System and traffic stable, maintaining current limits";
        return output;
    }
    
    private Map<String, String> generateReasoning(TrafficPattern pattern, 
                                                  SystemHealth health,
                                                  UserBehavior behavior, 
                                                  AnomalyScore anomaly,
                                                  DecisionOutput output) {
        Map<String, String> reasoning = new HashMap<>();
        reasoning.put("decision", output.reason);
        reasoning.put("systemStatus", String.format("CPU: %.1f%%, Memory: %.1f%%, Redis: %s", 
            health.getCpuUtilization() * 100, health.getMemoryUtilization() * 100, health.isRedisHealthy()));
        reasoning.put("trafficTrend", pattern.getTrend().getDirection() + " (Confidence: " + pattern.getConfidence() + ")");
        reasoning.put("anomalyStatus", anomaly.isAnomaly() ? anomaly.getSeverity() + " " + anomaly.getType() : "None");
        reasoning.put("userBehavior", "Burstiness: " + behavior.getBurstiness() + ", Rate: " + behavior.getAverageRequestRate());
        return reasoning;
    }
    
    @Data
    private static class DecisionOutput {
        boolean shouldAdapt;
        int capacity;
        int refillRate;
        double confidence;
        String reason;
    }
}