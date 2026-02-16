package com.bhuvesh.ratelimiter.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model for benchmark operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkRequest {
    
    @NotNull
    @Min(1)
    private Integer concurrentThreads = 10;
    
    @NotNull
    @Min(1)
    private Long requestsPerThread = 100L;
    
    @NotNull
    @Min(1)
    private Integer durationSeconds = 30;
    
    @NotNull
    @Min(1)
    private Integer tokensPerRequest = 1;
    
    @Min(0)
    private Long delayBetweenRequestsMs = 0L;
    
    private String keyPrefix = "benchmark";
}
