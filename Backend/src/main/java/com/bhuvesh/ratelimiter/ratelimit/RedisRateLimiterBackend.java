package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.Set;

/**
 * Redis-based distributed rate limiter backend.
 * Uses Redis for shared state across multiple application instances.
 */
@Getter
public class RedisRateLimiterBackend implements RateLimiterBackend {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final String keyPrefix;
    
    public RedisRateLimiterBackend(RedisTemplate<String, Object> redisTemplate) {
        this(redisTemplate, "rate_limit:");
    }
    
    public RedisRateLimiterBackend(RedisTemplate<String, Object> redisTemplate, String keyPrefix) {
        this.redisTemplate = redisTemplate;
        this.keyPrefix = keyPrefix;
    }
    
    @Override
    public RateLimiter getRateLimiter(String key, RateLimitConfig config) {
        String redisKey = keyPrefix + key;
        
        switch (config.getAlgorithm()) {
            case TOKEN_BUCKET:
                return new RedisTokenBucket(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case SLIDING_WINDOW:
                // For now, fallback to TokenBucket for SlidingWindow in Redis
                return new RedisTokenBucket(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case FIXED_WINDOW:
                return new RedisFixedWindow(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case LEAKY_BUCKET:
                return new RedisLeakyBucket(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            default:
                throw new IllegalArgumentException("Unknown algorithm: " + config.getAlgorithm());
        }
    }
    
    @Override
    public boolean isAvailable() {
        try {
            redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Void>) connection -> {
                connection.ping();
                return null;
            });
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public void clear() {
        try {
            Set<String> keys = redisTemplate.keys(keyPrefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
        }
    }
    
    public int getActiveCount() {
        try {
            Set<String> keys = redisTemplate.keys(keyPrefix + "*");
            return keys != null ? keys.size() : 0;
        } catch (Exception e) {
            return 0;
        }
    }
}
