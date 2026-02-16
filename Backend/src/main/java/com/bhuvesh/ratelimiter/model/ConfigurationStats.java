package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model representing statistics about the loaded rate limiter configuration.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationStats {
    private int totalKeyConfigs;
    private int totalPatternConfigs;
    private int cachedConfigurations;
}
