package com.bhuvesh.ratelimiter.ratelimit;

/**
 * Common interface for rate limiting algorithms.
 * Provides a unified API for different rate limiting strategies.
 */
public interface RateLimiter {
    
    /**
     * Attempts to consume the specified number of tokens.
     */
    boolean tryConsume(int tokens);
    
    /**
     * Get the current number of available tokens.
     */
    int getCurrentTokens();
    
    /**
     * Get the maximum capacity of this rate limiter.
     */
    int getCapacity();
    
    /**
     * Get the refill rate for this rate limiter.
     */
    int getRefillRate();
    
    /**
     * Get the last refill/update time in milliseconds.
     */
    long getLastRefillTime();
}
