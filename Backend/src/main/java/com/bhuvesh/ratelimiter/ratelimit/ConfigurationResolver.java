package com.bhuvesh.ratelimiter.ratelimit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service responsible for resolving rate limit configuration for specific keys.
 */
@Service
@RequiredArgsConstructor
public class ConfigurationResolver {
    
    private final RateLimiterConfiguration configuration;
    private final com.bhuvesh.ratelimiter.schedule.ScheduleManagerService scheduleManager;
    private final ConcurrentHashMap<String, RateLimitConfig> configCache = new ConcurrentHashMap<>();
    
    public RateLimitConfig resolveConfig(String key) {
        RateLimitConfig scheduledConfig = scheduleManager.getActiveConfig(key);
        if (scheduledConfig != null) return scheduledConfig;
        return configCache.computeIfAbsent(key, this::doResolveConfig);
    }
    
    private RateLimitConfig doResolveConfig(String key) {
        RateLimiterConfiguration.KeyConfig keyConfig = configuration.getKeys().get(key);
        if (keyConfig != null) return createConfig(keyConfig);
        
        for (Map.Entry<String, RateLimiterConfiguration.KeyConfig> entry : configuration.getPatterns().entrySet()) {
            if (matchesPattern(key, entry.getKey())) return createConfig(entry.getValue());
        }
        
        return configuration.getDefaultConfig();
    }
    
    private RateLimitConfig createConfig(RateLimiterConfiguration.KeyConfig keyConfig) {
        int capacity = keyConfig.getCapacity() > 0 ? keyConfig.getCapacity() : configuration.getCapacity();
        int refillRate = keyConfig.getRefillRate() > 0 ? keyConfig.getRefillRate() : configuration.getRefillRate();
        long cleanupInterval = (keyConfig.getCleanupIntervalMs() != null && keyConfig.getCleanupIntervalMs() > 0) 
            ? keyConfig.getCleanupIntervalMs() : configuration.getCleanupIntervalMs();
        RateLimitAlgorithm algorithm = keyConfig.getAlgorithm() != null ? keyConfig.getAlgorithm() : configuration.getAlgorithm();
        
        List<RateLimitConfig> subConfigs = null;
        if (keyConfig.getLayers() != null) {
            subConfigs = keyConfig.getLayers().stream()
                .map(l -> new RateLimitConfig(l.getCapacity(), l.getRefillRate(), cleanupInterval, l.getAlgorithm()))
                .collect(Collectors.toList());
        }
            
        return new RateLimitConfig(capacity, refillRate, cleanupInterval, algorithm, 
                                  keyConfig.getCombinationLogic(), subConfigs);
    }
    
    private boolean matchesPattern(String key, String pattern) {
        if (pattern.equals("*")) return true;
        if (!pattern.contains("*")) return key.equals(pattern);
        String regex = pattern.replace(".", "\\.").replace("*", ".*");
        return key.matches("^" + regex + "$");
    }
    
    public void clearCache() { configCache.clear(); }
    public void clearOverrides() { clearCache(); }
}