package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for admin key statistics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminKeyStats {
    private String key;
    private int capacity;
    private int refillRate;
    private long cleanupIntervalMs;
    private RateLimitAlgorithm algorithm;
    private long lastAccessTime;
    private boolean active;
}
