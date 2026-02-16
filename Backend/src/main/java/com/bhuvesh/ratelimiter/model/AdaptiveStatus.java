package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.Map;

/**
 * Response model for adaptive rate limiting status
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdaptiveStatus {
    
    private String key;
    private CurrentLimits currentLimits;
    private AdaptiveStatusInfo adaptiveStatus;
    private Instant timestamp = Instant.now();
    
    public AdaptiveStatus(String key, CurrentLimits currentLimits, AdaptiveStatusInfo adaptiveStatus) {
        this.key = key;
        this.currentLimits = currentLimits;
        this.adaptiveStatus = adaptiveStatus;
        this.timestamp = Instant.now();
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentLimits {
        private int capacity;
        private int refillRate;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdaptiveStatusInfo {
        private String mode;
        private double confidence;
        private RecommendedLimits recommendedLimits;
        private Map<String, String> reasoning;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedLimits {
        private int capacity;
        private int refillRate;
    }
}
