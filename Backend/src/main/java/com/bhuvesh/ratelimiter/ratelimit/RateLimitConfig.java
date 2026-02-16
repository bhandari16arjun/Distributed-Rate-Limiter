package dev.bnacar.distributedratelimiter.ratelimit;

import java.util.List;
import java.util.Objects;

/**
 * Configuration for rate limiting parameters.
 */
public class RateLimitConfig {
    private final int capacity;
    private final int refillRate;
    private final long cleanupIntervalMs;
    private final RateLimitAlgorithm algorithm;
    
    // Composite Fields
    private final CombinationLogic combinationLogic;
    private final List<RateLimitConfig> layers;

    public RateLimitConfig(int capacity, int refillRate, long cleanupIntervalMs, RateLimitAlgorithm algorithm) {
        this(capacity, refillRate, cleanupIntervalMs, algorithm, null, null);
    }

    public RateLimitConfig(int capacity, int refillRate, long cleanupIntervalMs, RateLimitAlgorithm algorithm, 
                          CombinationLogic combinationLogic, List<RateLimitConfig> layers) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.cleanupIntervalMs = cleanupIntervalMs;
        this.algorithm = algorithm;
        this.combinationLogic = combinationLogic;
        this.layers = layers;
    }

    public RateLimitConfig(int capacity, int refillRate, long cleanupIntervalMs) {
        this(capacity, refillRate, cleanupIntervalMs, RateLimitAlgorithm.TOKEN_BUCKET);
    }

    public RateLimitConfig(int capacity, int refillRate) {
        this(capacity, refillRate, 60000); // Default 60s cleanup interval
    }

    public int getCapacity() { return capacity; }
    public int getRefillRate() { return refillRate; }
    public long getCleanupIntervalMs() { return cleanupIntervalMs; }
    public RateLimitAlgorithm getAlgorithm() { return algorithm; }
    public CombinationLogic getCombinationLogic() { return combinationLogic; }
    public List<RateLimitConfig> getLayers() { return layers; }

    @Override
    public String toString() {
        return "RateLimitConfig{" +
                "capacity=" + capacity +
                ", refillRate=" + refillRate +
                ", algorithm=" + algorithm +
                ", combinationLogic=" + combinationLogic +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RateLimitConfig that = (RateLimitConfig) o;
        return capacity == that.capacity && 
               refillRate == that.refillRate && 
               cleanupIntervalMs == that.cleanupIntervalMs &&
               algorithm == that.algorithm &&
               combinationLogic == that.combinationLogic &&
               Objects.equals(layers, that.layers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(capacity, refillRate, cleanupIntervalMs, algorithm, combinationLogic, layers);
    }
}
