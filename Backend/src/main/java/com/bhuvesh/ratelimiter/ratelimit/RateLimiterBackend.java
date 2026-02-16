package com.bhuvesh.ratelimiter.ratelimit;

/**
 * Strategy interface for rate limiter backends.
 * Allows pluggable storage backends (primarily Redis).
 */
public interface RateLimiterBackend {
    
    /**
     * Get or create a rate limiter for the given key and configuration.
     */
    RateLimiter getRateLimiter(String key, RateLimitConfig config);
    
    /**
     * Check if this backend is available/healthy.
     */
    boolean isAvailable();
    
    /**
     * Clear all rate limiters.
     */
    void clear();
    
    /**
     * Get the number of active rate limiters.
     */
    int getActiveCount();
}
