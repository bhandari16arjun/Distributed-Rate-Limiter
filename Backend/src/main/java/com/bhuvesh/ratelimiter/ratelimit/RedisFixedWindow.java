package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.core.io.ClassPathResource;

import java.util.Collections;
import java.util.List;

/**
 * Redis-based distributed fixed window implementation.
 * Uses Lua scripts for atomic operations.
 */
@Getter
public class RedisFixedWindow implements RateLimiter {
    
    private final String key;
    private final int capacity;
    private final int refillRate; // For compatibility
    private final long windowDurationMs;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisScript<List> fixedWindowScript;
    
    public RedisFixedWindow(String key, int capacity, int refillRate, RedisTemplate<String, Object> redisTemplate) {
        this(key, capacity, refillRate, 60000, redisTemplate);
    }
    
    public RedisFixedWindow(String key, int capacity, int refillRate, long windowDurationMs, RedisTemplate<String, Object> redisTemplate) {
        this.key = key;
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.windowDurationMs = windowDurationMs;
        this.redisTemplate = redisTemplate;
        
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/fixed-window.lua"));
        script.setResultType(List.class);
        this.fixedWindowScript = script;
    }
    
    @Override
    public boolean tryConsume(int tokens) {
        if (tokens <= 0) return false;
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                fixedWindowScript,
                Collections.singletonList(key),
                capacity, windowDurationMs, tokens, currentTime
            );
            if (result != null && !result.isEmpty()) {
                Number success = (Number) result.get(0);
                return success != null && success.intValue() == 1;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public int getCurrentTokens() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                fixedWindowScript,
                Collections.singletonList(key),
                capacity, windowDurationMs, 0, currentTime
            );
            if (result != null && result.size() >= 2) {
                Number remainingTokens = (Number) result.get(1);
                return remainingTokens != null ? remainingTokens.intValue() : 0;
            }
            return capacity;
        } catch (Exception e) {
            return capacity;
        }
    }
    
    @Override
    public long getLastRefillTime() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                fixedWindowScript,
                Collections.singletonList(key),
                capacity, windowDurationMs, 0, currentTime
            );
            if (result != null && result.size() >= 4) {
                Number windowStart = (Number) result.get(3);
                return windowStart != null ? windowStart.longValue() : currentTime;
            }
            return currentTime;
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }
    
    public int getCurrentUsage() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                fixedWindowScript,
                Collections.singletonList(key),
                capacity, windowDurationMs, 0, currentTime
            );
            if (result != null && result.size() >= 3) {
                Number currentCount = (Number) result.get(2);
                return currentCount != null ? currentCount.intValue() : 0;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }
    
    public long getWindowTimeRemaining() {
        long currentTime = System.currentTimeMillis();
        long currentWindowStart = (currentTime / windowDurationMs) * windowDurationMs;
        long windowEnd = currentWindowStart + windowDurationMs;
        return Math.max(0, windowEnd - currentTime);
    }
}
