package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class RateLimitConfig {
    private final int capacity;
    private final int refillRate;
    private final long cleanupIntervalMs;
    private final RateLimitAlgorithm algorithm;
    private CombinationLogic combinationLogic;
    private List<RateLimitConfig> layers;

    public RateLimitConfig(int capacity, int refillRate, long cleanupIntervalMs, RateLimitAlgorithm algorithm) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.cleanupIntervalMs = cleanupIntervalMs;
        this.algorithm = algorithm;
    }

    public RateLimitConfig(int capacity, int refillRate, long cleanupIntervalMs, RateLimitAlgorithm algorithm, 
                          CombinationLogic combinationLogic, List<RateLimitConfig> layers) {
        this(capacity, refillRate, cleanupIntervalMs, algorithm);
        this.combinationLogic = combinationLogic;
        this.layers = layers;
    }

    public RateLimitConfig(int capacity, int refillRate) {
        this(capacity, refillRate, 60000, RateLimitAlgorithm.TOKEN_BUCKET);
    }
}