package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.core.io.ClassPathResource;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Redis-based distributed leaky bucket implementation.
 * Uses Lua scripts for atomic queue operations and consistent leak rate processing.
 */
@Getter
public class RedisLeakyBucket implements RateLimiter {
    
    private final String key;
    private final int queueCapacity;
    private final double leakRatePerSecond;
    private final long maxQueueTimeMs;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisScript<List> leakyBucketScript;
    
    public RedisLeakyBucket(String key, int queueCapacity, double leakRatePerSecond, 
                           long maxQueueTimeMs, RedisTemplate<String, Object> redisTemplate) {
        this.key = "leaky_bucket:" + key;
        this.queueCapacity = queueCapacity;
        this.leakRatePerSecond = leakRatePerSecond;
        this.maxQueueTimeMs = maxQueueTimeMs;
        this.redisTemplate = redisTemplate;
        
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/leaky-bucket.lua"));
        script.setResultType(List.class);
        this.leakyBucketScript = script;
    }
    
    public RedisLeakyBucket(String key, int queueCapacity, double leakRatePerSecond, 
                           RedisTemplate<String, Object> redisTemplate) {
        this(key, queueCapacity, leakRatePerSecond, 5000, redisTemplate);
    }
    
    @Override
    public boolean tryConsume(int tokens) {
        if (tokens <= 0) return false;
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                leakyBucketScript,
                Collections.singletonList(key),
                queueCapacity, leakRatePerSecond, tokens, currentTime, maxQueueTimeMs
            );
            if (result != null && !result.isEmpty()) {
                Object successValue = result.get(0);
                if (successValue instanceof Number) return ((Number) successValue).intValue() == 1;
            }
            return false;
        } catch (Exception e) {
            throw new RuntimeException("Redis leaky bucket operation failed for key: " + key, e);
        }
    }
    
    @Override
    public int getCurrentTokens() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                leakyBucketScript,
                Collections.singletonList(key),
                queueCapacity, leakRatePerSecond, 0, currentTime, maxQueueTimeMs
            );
            if (result != null && result.size() >= 2) {
                Object queueSizeValue = result.get(1);
                if (queueSizeValue instanceof Number) {
                    int currentQueueSize = ((Number) queueSizeValue).intValue();
                    return Math.max(0, queueCapacity - currentQueueSize);
                }
            }
            return queueCapacity;
        } catch (Exception e) {
            throw new RuntimeException("Redis leaky bucket state query failed for key: " + key, e);
        }
    }
    
    @Override
    public int getCapacity() {
        return queueCapacity;
    }
    
    @Override
    public int getRefillRate() {
        return (int) Math.ceil(leakRatePerSecond);
    }
    
    @Override
    public long getLastRefillTime() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                leakyBucketScript,
                Collections.singletonList(key),
                queueCapacity, leakRatePerSecond, 0, currentTime, maxQueueTimeMs
            );
            if (result != null && result.size() >= 5) {
                Object timeValue = result.get(4);
                if (timeValue instanceof Number) return ((Number) timeValue).longValue();
            }
            return System.currentTimeMillis();
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }
    
    public int getQueueSize() {
        try {
            long currentTime = System.currentTimeMillis();
            List<Object> result = redisTemplate.execute(
                leakyBucketScript,
                Collections.singletonList(key),
                queueCapacity, leakRatePerSecond, 0, currentTime, maxQueueTimeMs
            );
            if (result != null && result.size() >= 2) {
                Object queueSizeValue = result.get(1);
                if (queueSizeValue instanceof Number) return ((Number) queueSizeValue).intValue();
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }
    
    public long getEstimatedWaitTime(int tokens) {
        if (tokens <= 0) return 0;
        try {
            int currentQueueSize = getQueueSize();
            int availableCapacity = queueCapacity - currentQueueSize;
            if (tokens > availableCapacity) return -1;
            return (long) ((currentQueueSize + tokens) / leakRatePerSecond * 1000);
        } catch (Exception e) {
            return -1;
        }
    }
    
    public CompletableFuture<Boolean> enqueueRequest(int tokens) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        try {
            future.complete(tryConsume(tokens));
        } catch (Exception e) {
            future.completeExceptionally(e);
        }
        return future;
    }
    
    public void clearQueue() {
        try {
            redisTemplate.delete(key + ":queue");
            redisTemplate.delete(key + ":meta");
        } catch (Exception e) {
            throw new RuntimeException("Failed to clear leaky bucket queue for key: " + key, e);
        }
    }
}
