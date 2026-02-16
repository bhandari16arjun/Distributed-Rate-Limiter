package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Redis-based distributed rate limiter backend.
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
            case FIXED_WINDOW:
                return new RedisFixedWindow(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case LEAKY_BUCKET:
                return new RedisLeakyBucket(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case SLIDING_WINDOW:
                return new RedisTokenBucket(redisKey, config.getCapacity(), config.getRefillRate(), redisTemplate);
            case COMPOSITE:
                return createComposite(key, config);
            default:
                throw new IllegalArgumentException("Unknown algorithm: " + config.getAlgorithm());
        }
    }

    private RateLimiter createComposite(String key, RateLimitConfig config) {
        List<LimitComponent> components = new ArrayList<>();
        if (config.getLayers() != null) {
            for (int i = 0; i < config.getLayers().size(); i++) {
                RateLimitConfig layerConfig = config.getLayers().get(i);
                // Recursively get individual limiters for each layer
                RateLimiter limiter = getRateLimiter(key + ":layer:" + i, layerConfig);
                components.add(new LimitComponent("layer-" + i, limiter, 1.0, i));
            }
        }
        return new CompositeRateLimiter(components, config.getCombinationLogic() != null ? config.getCombinationLogic() : CombinationLogic.ALL_MUST_PASS);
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
            if (keys != null && !keys.isEmpty()) redisTemplate.delete(keys);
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