package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SystemHealth {
    private final double cpuUtilization;
    private final double memoryUtilization;
    private final double responseTimeP95;
    private final double errorRate;
    @Builder.Default
    private final boolean redisHealthy = true;
    @Builder.Default
    private final boolean downstreamServicesHealthy = true;
}