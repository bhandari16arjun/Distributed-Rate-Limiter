package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AnomalyScore {
    private final boolean isAnomaly;
    private final String severity; // LOW, MEDIUM, HIGH, CRITICAL
    private final String type; // SPIKE, DROP, UNUSUAL_PATTERN, SUSTAINED_HIGH, SUSTAINED_LOW
    private final double confidence;
    private final double zScore;
}