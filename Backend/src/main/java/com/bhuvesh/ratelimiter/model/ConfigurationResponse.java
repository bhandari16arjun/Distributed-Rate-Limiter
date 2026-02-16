package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import com.bhuvesh.ratelimiter.ratelimit.CombinationLogic;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;
import java.util.List;

/**
 * Enhanced response model to include composite layer details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationResponse {
    private int defaultCapacity;
    private int defaultRefillRate;
    private long defaultWindowMs;
    private RateLimitAlgorithm defaultAlgorithm;
    private CombinationLogic defaultCombinationLogic;
    private List<LayerResponse> defaultLayers;
    private Map<String, KeyConfigResponse> keys;
    private Map<String, KeyConfigResponse> patterns;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeyConfigResponse {
        private Integer capacity;
        private Integer refillRate;
        private Long windowMs;
        private RateLimitAlgorithm algorithm;
        private CombinationLogic combinationLogic;
        private List<LayerResponse> layers;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LayerResponse {
        private String name;
        private RateLimitAlgorithm algorithm;
        private int capacity;
        private int refillRate;
    }
}