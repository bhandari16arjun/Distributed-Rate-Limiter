package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

/**
 * Response model for retrieving the current rate limiter configuration.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationResponse {
    private int defaultCapacity;
    private int defaultRefillRate;
    private long defaultWindowMs;
    private RateLimitAlgorithm defaultAlgorithm;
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
    }
}
