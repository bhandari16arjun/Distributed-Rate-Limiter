package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model for updating the default rate limiter configuration.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DefaultConfigRequest {
    @NotNull(message = "Capacity must be specified")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;
    
    @NotNull(message = "Refill rate must be specified")
    @Min(value = 1, message = "Refill rate must be at least 1")
    private Integer refillRate;
    
    @NotNull(message = "Window duration must be specified")
    @Min(value = 1000, message = "Window duration must be at least 1000ms")
    private Long windowMs;
    
    @NotNull(message = "Algorithm must be specified")
    private RateLimitAlgorithm algorithm;
}
