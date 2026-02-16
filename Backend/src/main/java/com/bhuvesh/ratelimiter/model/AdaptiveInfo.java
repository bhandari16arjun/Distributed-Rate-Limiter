package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * Adaptive information included in rate limit check responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdaptiveInfo {
    
    private OriginalLimits originalLimits;
    private CurrentLimits currentLimits;
    private String adaptationReason;
    private Instant adjustmentTimestamp;
    private String nextEvaluationIn;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OriginalLimits {
        private int capacity;
        private int refillRate;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentLimits {
        private int capacity;
        private int refillRate;
    }
}
