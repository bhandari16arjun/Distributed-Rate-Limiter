package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Getter;
import java.time.Instant;
import java.util.Map;

@Getter
@Builder
public class AdaptationDecision {
    private final boolean shouldAdapt;
    private final int recommendedCapacity;
    private final int recommendedRefillRate;
    private final double confidence;
    private final Map<String, String> reasoning;
    @Builder.Default
    private final Instant timestamp = Instant.now();
}