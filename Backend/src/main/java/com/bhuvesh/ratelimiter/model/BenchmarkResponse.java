package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for benchmark operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkResponse {
    
    private boolean success;
    private String errorMessage;
    private long totalRequests;
    private long successfulRequests;
    private long errorRequests;
    private double durationSeconds;
    private double throughputPerSecond;
    private double successRate;
    private int concurrentThreads;
    private long requestsPerThread;
    
    // Constructor for successful benchmark
    public BenchmarkResponse(
            long totalRequests, 
            long successfulRequests, 
            long errorRequests,
            double durationSeconds, 
            double throughputPerSecond, 
            double successRate,
            int concurrentThreads, 
            long requestsPerThread) {
        this.success = true;
        this.errorMessage = null;
        this.totalRequests = totalRequests;
        this.successfulRequests = successfulRequests;
        this.errorRequests = errorRequests;
        this.durationSeconds = durationSeconds;
        this.throughputPerSecond = throughputPerSecond;
        this.successRate = successRate;
        this.concurrentThreads = concurrentThreads;
        this.requestsPerThread = requestsPerThread;
    }
    
    // Constructor for error response
    public static BenchmarkResponse error(String errorMessage) {
        return new BenchmarkResponse(false, errorMessage, 0, 0, 0, 0, 0, 0, 0, 0);
    }
    
    /**
     * Check if the benchmark meets the performance target.
     */
    public boolean meetsPerformanceTarget(double targetThroughput) {
        return success && throughputPerSecond >= targetThroughput;
    }
}
