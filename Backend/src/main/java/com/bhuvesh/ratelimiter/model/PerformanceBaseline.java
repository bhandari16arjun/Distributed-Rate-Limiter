package com.bhuvesh.ratelimiter.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Model representing a performance baseline for regression detection.
 */
@Data
@NoArgsConstructor
public class PerformanceBaseline {
    
    @NotNull
    @JsonProperty("testName")
    private String testName;
    
    @NotNull
    @JsonProperty("averageResponseTime")
    private Double averageResponseTime;
    
    @NotNull
    @JsonProperty("maxResponseTime")
    private Double maxResponseTime;
    
    @NotNull
    @JsonProperty("throughputPerSecond")
    private Double throughputPerSecond;
    
    @NotNull
    @JsonProperty("successRate")
    private Double successRate;
    
    @NotNull
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("commitHash")
    private String commitHash;
    
    @JsonProperty("buildNumber")
    private String buildNumber;
    
    @JsonProperty("environment")
    private String environment;

    // Constructor for creating baseline from test results
    public PerformanceBaseline(String testName, Double averageResponseTime, Double maxResponseTime,
                             Double throughputPerSecond, Double successRate) {
        this.testName = testName;
        this.averageResponseTime = averageResponseTime;
        this.maxResponseTime = maxResponseTime;
        this.throughputPerSecond = throughputPerSecond;
        this.successRate = successRate;
        this.timestamp = LocalDateTime.now();
    }

    // Full constructor
    public PerformanceBaseline(String testName, Double averageResponseTime, Double maxResponseTime,
                             Double throughputPerSecond, Double successRate, LocalDateTime timestamp,
                             String commitHash, String buildNumber, String environment) {
        this(testName, averageResponseTime, maxResponseTime, throughputPerSecond, successRate);
        this.timestamp = timestamp;
        this.commitHash = commitHash;
        this.buildNumber = buildNumber;
        this.environment = environment;
    }
}
