package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.ConfigurationResponse;
import com.bhuvesh.ratelimiter.model.ConfigurationStats;
import com.bhuvesh.ratelimiter.model.DefaultConfigRequest;
import com.bhuvesh.ratelimiter.ratelimit.ConfigurationResolver;
import com.bhuvesh.ratelimiter.ratelimit.RateLimiterConfiguration;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for managing rate limiter configuration dynamically.
 * Allows updating defaults, keys, and patterns without restarting the application.
 */
@RestController
@RequestMapping("/api/ratelimit/config")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RateLimitConfigController {

    private final RateLimiterConfiguration configuration;
    private final ConfigurationResolver configurationResolver;
    private final DistributedRateLimiterService rateLimiterService;

    /**
     * Get the current active configuration.
     */
    @GetMapping
    public ResponseEntity<ConfigurationResponse> getConfiguration() {
        ConfigurationResponse response = new ConfigurationResponse(
            configuration.getDefaultCapacity(),
            configuration.getDefaultRefillRate(),
            configuration.getDefaultWindowMs(),
            configuration.getDefaultAlgorithm(),
            mapToResponse(configuration.getKeys()),
            mapToResponse(configuration.getPatterns())
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Update the global default rate limit settings.
     */
    @PostMapping("/default")
    public ResponseEntity<String> updateDefault(@RequestBody DefaultConfigRequest request) {
        configuration.setDefaultCapacity(request.getCapacity());
        configuration.setDefaultRefillRate(request.getRefillRate());
        configuration.setDefaultWindowMs(request.getWindowMs());
        configuration.setDefaultAlgorithm(request.getAlgorithm());
        reload();
        return ResponseEntity.ok("Default configuration updated and caches reloaded");
    }

    /**
     * Set or update a specific configuration for a key.
     */
    @PostMapping("/keys/{key}")
    public ResponseEntity<String> updateKey(@PathVariable String key, @RequestBody RateLimiterConfiguration.KeyConfig config) {
        configuration.getKeys().put(key, config);
        reload();
        return ResponseEntity.ok("Configuration updated for key: " + key);
    }

    /**
     * Set or update a pattern-based configuration.
     */
    @PostMapping("/patterns")
    public ResponseEntity<String> updatePattern(@RequestParam String pattern, @RequestBody RateLimiterConfiguration.KeyConfig config) {
        configuration.getPatterns().put(pattern, config);
        reload();
        return ResponseEntity.ok("Configuration updated for pattern: " + pattern);
    }

    /**
     * Perform a system-wide configuration reload.
     */
    @PostMapping("/reload")
    public ResponseEntity<String> reload() {
        configurationResolver.clearCache();
        rateLimiterService.clearAllBuckets();
        return ResponseEntity.ok("Configuration reloaded: local caches and Redis buckets cleared");
    }

    /**
     * Get statistics about the current configuration state.
     */
    @GetMapping("/stats")
    public ResponseEntity<ConfigurationStats> getStats() {
        return ResponseEntity.ok(new ConfigurationStats(
            configuration.getKeys().size(),
            configuration.getPatterns().size(),
            0 // Cache size not directly exposed in simplified resolver
        ));
    }

    private Map<String, ConfigurationResponse.KeyConfigResponse> mapToResponse(Map<String, RateLimiterConfiguration.KeyConfig> source) {
        return source.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> new ConfigurationResponse.KeyConfigResponse(
                    e.getValue().getCapacity(),
                    e.getValue().getRefillRate(),
                    e.getValue().getWindowMs(),
                    e.getValue().getAlgorithm()
                )
            ));
    }
}
