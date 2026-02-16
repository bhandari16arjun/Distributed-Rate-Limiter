package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model for updating admin limits.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLimitRequest {
    @NotNull(message = "Capacity must be specified")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;
    
    @NotNull(message = "Refill rate must be specified")
    @Min(value = 1, message = "Refill rate must be at least 1")
    private Integer refillRate;
    
    @Min(value = 1000, message = "Cleanup interval must be at least 1000ms")
    private Long cleanupIntervalMs;
    
    private RateLimitAlgorithm algorithm;
}
