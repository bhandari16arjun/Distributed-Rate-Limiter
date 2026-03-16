package com.bhuvesh.ratelimiter.persistence;

import com.bhuvesh.ratelimiter.ratelimit.RateLimiterConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigurationPersistenceService {

    private final StringRedisTemplate redisTemplate;
    private final RateLimiterConfiguration configuration;
    private final ObjectMapper objectMapper;

    private static final String REDIS_CONFIG_KEY = "ratelimiter:config:v1";

    /**
     * Load configuration from Redis at startup.
     */
    @PostConstruct
    public void loadFromRedis() {
        try {
            String json = redisTemplate.opsForValue().get(REDIS_CONFIG_KEY);
            if (json != null) {
                log.info("Loading configuration from Redis...");
                Map<String, Object> configMap = objectMapper.readValue(json, Map.class);
                applyConfiguration(configMap);
                log.info("Configuration successfully loaded from Redis.");
            } else {
                log.info("No saved configuration found in Redis. Using defaults from application.properties.");
                // Optionally save defaults to Redis now
                saveToRedis();
            }
        } catch (Exception e) {
            log.error("Failed to load configuration from Redis: {}", e.getMessage());
        }
    }

    /**
     * Save the current state of the configuration bean to Redis.
     */
    public void saveToRedis() {
        try {
            Map<String, Object> configMap = new HashMap<>();
            configMap.put("capacity", configuration.getCapacity());
            configMap.put("refillRate", configuration.getRefillRate());
            configMap.put("cleanupIntervalMs", configuration.getCleanupIntervalMs());
            configMap.put("algorithm", configuration.getAlgorithm());
            configMap.put("keys", configuration.getKeys());
            configMap.put("patterns", configuration.getPatterns());

            String json = objectMapper.writeValueAsString(configMap);
            redisTemplate.opsForValue().set(REDIS_CONFIG_KEY, json);
            log.debug("Configuration saved to Redis.");
        } catch (Exception e) {
            log.error("Failed to save configuration to Redis: {}", e.getMessage());
        }
    }

    private void applyConfiguration(Map<String, Object> configMap) {
        if (configMap.containsKey("capacity")) {
            configuration.setCapacity((Integer) configMap.get("capacity"));
        }
        if (configMap.containsKey("refillRate")) {
            configuration.setRefillRate((Integer) configMap.get("refillRate"));
        }
        if (configMap.containsKey("cleanupIntervalMs")) {
            Object val = configMap.get("cleanupIntervalMs");
            if (val instanceof Integer) {
                configuration.setCleanupIntervalMs(((Integer) val).longValue());
            } else if (val instanceof Long) {
                configuration.setCleanupIntervalMs((Long) val);
            }
        }
        if (configMap.containsKey("algorithm")) {
            configuration.setAlgorithm(com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm.valueOf((String) configMap.get("algorithm")));
        }
        
        // Load Keys
        if (configMap.containsKey("keys")) {
            Map<String, Object> keysMap = (Map<String, Object>) configMap.get("keys");
            Map<String, RateLimiterConfiguration.KeyConfig> typedKeys = new HashMap<>();
            keysMap.forEach((k, v) -> typedKeys.put(k, objectMapper.convertValue(v, RateLimiterConfiguration.KeyConfig.class)));
            configuration.setKeys(typedKeys);
        }

        // Load Patterns
        if (configMap.containsKey("patterns")) {
            Map<String, Object> patternsMap = (Map<String, Object>) configMap.get("patterns");
            Map<String, RateLimiterConfiguration.KeyConfig> typedPatterns = new HashMap<>();
            patternsMap.forEach((k, v) -> typedPatterns.put(k, objectMapper.convertValue(v, RateLimiterConfiguration.KeyConfig.class)));
            configuration.setPatterns(typedPatterns);
        }
    }
}
