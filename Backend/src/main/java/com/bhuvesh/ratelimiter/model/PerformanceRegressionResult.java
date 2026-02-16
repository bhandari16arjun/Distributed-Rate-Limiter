package com.bhuvesh.ratelimiter.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Model representing the result of a performance regression analysis.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceRegressionResult {
    
    @JsonProperty("hasRegression")
    private boolean hasRegression;
    
    @JsonProperty("testName")
    private String testName;
    
    @JsonProperty("currentBaseline")
    private PerformanceBaseline currentBaseline;
    
    @JsonProperty("previousBaseline")
    private PerformanceBaseline previousBaseline;
    
    @JsonProperty("regressionDetails")
    private List<String> regressionDetails;
    
    @JsonProperty("regressionSeverity")
    private RegressionSeverity regressionSeverity;
    
    @JsonProperty("thresholds")
    private RegressionThresholds thresholds;

    public enum RegressionSeverity {
        NONE,
        MINOR,
        MODERATE,
        MAJOR,
        CRITICAL
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegressionThresholds {
        @JsonProperty("responseTimeThreshold")
        private double responseTimeThreshold = 20.0; // 20% increase
        
        @JsonProperty("throughputThreshold")
        private double throughputThreshold = 15.0; // 15% decrease
        
        @JsonProperty("successRateThreshold")
        private double successRateThreshold = 5.0; // 5% decrease
    }

    // Constructor for creating regression result from test results
    public PerformanceRegressionResult(String testName, PerformanceBaseline currentBaseline, 
                                     PerformanceBaseline previousBaseline) {
        this.testName = testName;
        this.currentBaseline = currentBaseline;
        this.previousBaseline = previousBaseline;
        this.thresholds = new RegressionThresholds();
    }
}
