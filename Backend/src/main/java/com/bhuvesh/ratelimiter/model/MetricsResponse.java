package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Map;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MetricsResponse {
    private Map<String, KeyMetrics> keyMetrics;
    private boolean redisConnected;
    private long totalAllowedRequests;
    private long totalDeniedRequests;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeyMetrics {
        private long allowedRequests;
        private long deniedRequests;
        private long lastAccessTime;
    }
}
