package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.AdminKeyStats;
import com.bhuvesh.ratelimiter.model.AdminKeysResponse;
import com.bhuvesh.ratelimiter.model.AdminLimitRequest;
import com.bhuvesh.ratelimiter.model.AdminLimitResponse;
import com.bhuvesh.ratelimiter.persistence.ConfigurationPersistenceService;
import com.bhuvesh.ratelimiter.ratelimit.ConfigurationResolver;
import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import com.bhuvesh.ratelimiter.ratelimit.RateLimiterConfiguration;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin controller for managing rate limits and monitoring system state.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final DistributedRateLimiterService rateLimiterService;
    private final RateLimiterConfiguration configuration;
    private final ConfigurationResolver configurationResolver;
    private final ConfigurationPersistenceService persistenceService;

    /**
     * Get current limits for a specific key.
     */
    @GetMapping("/limits/{key}")
    public ResponseEntity<AdminLimitResponse> getKeyLimits(@PathVariable String key) {
        RateLimitConfig config = configurationResolver.resolveConfig(key);
        
        AdminLimitResponse response = new AdminLimitResponse(
            true,
            key,
            config,
            "Configuration retrieved"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Update limits for a specific key.
     */
    @PutMapping("/limits/{key}")
    public ResponseEntity<AdminLimitResponse> updateKeyLimits(
            @PathVariable String key,
            @Valid @RequestBody AdminLimitRequest request) {
        
        RateLimiterConfiguration.KeyConfig keyConfig = new RateLimiterConfiguration.KeyConfig();
        keyConfig.setCapacity(request.getCapacity());
        keyConfig.setRefillRate(request.getRefillRate());
        keyConfig.setCleanupIntervalMs(request.getCleanupIntervalMs() != null ? request.getCleanupIntervalMs() : 60000L);
        keyConfig.setAlgorithm(request.getAlgorithm() != null ? request.getAlgorithm() : RateLimitAlgorithm.TOKEN_BUCKET);

        configuration.putKey(key, keyConfig);
        configurationResolver.clearCache();
        persistenceService.saveToRedis();

        RateLimitConfig updatedConfig = configurationResolver.resolveConfig(key);
        return ResponseEntity.ok(new AdminLimitResponse(true, key, updatedConfig, "Configuration updated successfully"));
    }

    /**
     * Remove limits for a specific key.
     */
    @DeleteMapping("/limits/{key}")
    public ResponseEntity<String> removeKeyLimits(@PathVariable String key) {
        configuration.removeKey(key);
        configurationResolver.clearCache();
        persistenceService.saveToRedis();
        return ResponseEntity.ok("Limits removed for key: " + key);
    }

    /**
     * Clear all buckets and cache.
     */
    @PostMapping("/clear")
    public ResponseEntity<String> clearAll() {
        rateLimiterService.clearAllBuckets();
        return ResponseEntity.ok("All rate limit buckets and configuration caches cleared");
    }
}
