package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.ConfigurationResponse;
import com.bhuvesh.ratelimiter.model.ConfigurationStats;
import com.bhuvesh.ratelimiter.model.DefaultConfigRequest;
import com.bhuvesh.ratelimiter.persistence.ConfigurationPersistenceService;
import com.bhuvesh.ratelimiter.ratelimit.ConfigurationResolver;
import com.bhuvesh.ratelimiter.ratelimit.RateLimiterConfiguration;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ratelimit/config")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RateLimitConfigController {

    private final RateLimiterConfiguration configuration;
    private final ConfigurationResolver configurationResolver;
    private final DistributedRateLimiterService rateLimiterService;
    private final ConfigurationPersistenceService persistenceService;

    @GetMapping
    public ResponseEntity<ConfigurationResponse> getConfiguration() {
        ConfigurationResponse response = new ConfigurationResponse(
            configuration.getCapacity(),
            configuration.getRefillRate(),
            configuration.getCleanupIntervalMs(),
            configuration.getAlgorithm(),
            null, // Default logic not in base config
            null, // Default layers not in base config
            mapToResponse(configuration.getKeys()),
            mapToResponse(configuration.getPatterns())
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/default")
    public ResponseEntity<String> updateDefaultConfig(@RequestBody DefaultConfigRequest request) {
        if (request.getCapacity() != null) configuration.setCapacity(request.getCapacity());
        if (request.getRefillRate() != null) configuration.setRefillRate(request.getRefillRate());
        if (request.getWindowMs() != null) configuration.setCleanupIntervalMs(request.getWindowMs());
        if (request.getAlgorithm() != null) configuration.setAlgorithm(request.getAlgorithm());
        
        configurationResolver.clearCache();
        persistenceService.saveToRedis();
        return ResponseEntity.ok("Default configuration updated");
    }

    @PostMapping("/keys/{key}")
    public ResponseEntity<String> updateKey(@PathVariable String key, @RequestBody RateLimiterConfiguration.KeyConfig config) {
        configuration.putKey(key, config);
        configurationResolver.clearCache();
        persistenceService.saveToRedis();
        return ResponseEntity.ok("Key configuration updated");
    }

    @PostMapping("/patterns")
    public ResponseEntity<String> updatePattern(@RequestParam String pattern, @RequestBody RateLimiterConfiguration.KeyConfig config) {
        configuration.putPattern(pattern, config);
        configurationResolver.clearCache();
        persistenceService.saveToRedis();
        return ResponseEntity.ok("Pattern configuration updated");
    }

    @PostMapping("/reload")
    public ResponseEntity<String> reload() {
        configurationResolver.clearCache();
        rateLimiterService.clearAllBuckets();
        persistenceService.loadFromRedis();
        return ResponseEntity.ok("Reloaded and configuration re-synced from Redis");
    }

    private Map<String, ConfigurationResponse.KeyConfigResponse> mapToResponse(Map<String, RateLimiterConfiguration.KeyConfig> source) {
        return source.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> {
                    var cfg = e.getValue();
                    List<ConfigurationResponse.LayerResponse> layers = null;
                    if (cfg.getLayers() != null) {
                        layers = cfg.getLayers().stream()
                            .map(l -> new ConfigurationResponse.LayerResponse(l.getName(), l.getAlgorithm(), l.getCapacity(), l.getRefillRate()))
                            .collect(Collectors.toList());
                    }
                    return new ConfigurationResponse.KeyConfigResponse(
                        cfg.getCapacity(), cfg.getRefillRate(), cfg.getCleanupIntervalMs(), 
                        cfg.getAlgorithm(), cfg.getCombinationLogic(), layers
                    );
                }
            ));
    }
}