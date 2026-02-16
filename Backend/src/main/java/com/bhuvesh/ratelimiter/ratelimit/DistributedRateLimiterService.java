package com.bhuvesh.ratelimiter.ratelimit;

import com.bhuvesh.ratelimiter.monitoring.MetricsService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Distributed rate limiter service that uses Redis as primary backend.
 */
@Service
@Primary
@ConditionalOnProperty(name = "ratelimiter.redis.enabled", havingValue = "true", matchIfMissing = true)
@Getter
public class DistributedRateLimiterService {
    
    private final ConfigurationResolver configurationResolver;
    private final RateLimiterBackend primaryBackend;
    private final MetricsService metricsService;
    
    @Autowired
    public DistributedRateLimiterService(
            ConfigurationResolver configurationResolver,
            RedisTemplate<String, Object> redisTemplate,
            MetricsService metricsService) {
        this.configurationResolver = configurationResolver;
        this.primaryBackend = new RedisRateLimiterBackend(redisTemplate);
        this.metricsService = metricsService;
    }
    
    public DistributedRateLimiterService(
            ConfigurationResolver configurationResolver,
            RateLimiterBackend primaryBackend,
            MetricsService metricsService) {
        this.configurationResolver = configurationResolver;
        this.primaryBackend = primaryBackend;
        this.metricsService = metricsService;
    }
    
    public boolean isAllowed(String key, int tokens) {
        if (tokens <= 0) return false;
        
        long startTime = System.currentTimeMillis();
        RateLimitConfig config = configurationResolver.resolveConfig(key);
        try {
            RateLimiter rateLimiter = primaryBackend.getRateLimiter(key, config);
            boolean allowed = rateLimiter.tryConsume(tokens);
            
            long duration = System.currentTimeMillis() - startTime;
            if (metricsService != null) {
                if (allowed) {
                    metricsService.recordAllowedRequest(key);
                } else {
                    metricsService.recordDeniedRequest(key);
                }
                metricsService.recordProcessingTime(key, duration);
            }
            
            return allowed;
        } catch (RuntimeException ex) {
            // Redis failure - fail closed (deny)
            return false;
        }
    }
    
    public boolean isUsingRedis() {
        return primaryBackend.isAvailable();
    }
    
    public int getActiveBucketCount() {
        return primaryBackend.getActiveCount();
    }
    
    public void clearAllBuckets() {
        primaryBackend.clear();
        configurationResolver.clearOverrides();
        if (metricsService != null) {
            metricsService.clearMetrics();
        }
    }
}
