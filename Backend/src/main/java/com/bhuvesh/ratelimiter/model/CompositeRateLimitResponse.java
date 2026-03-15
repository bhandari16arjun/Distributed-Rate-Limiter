package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.CombinationLogic;
import lombok.Getter;
import lombok.ToString;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@NoArgsConstructor
public class CompositeRateLimitResponse extends RateLimitResponse {
    
    private Map<String, ComponentResult> componentResults;
    private String limitingComponent;
    private CombinationResult combinationResult;
    
    public CompositeRateLimitResponse(String key, int tokensRequested, boolean allowed,
                                    Map<String, ComponentResult> componentResults,
                                    String limitingComponent,
                                    CombinationResult combinationResult) {
        super(key, tokensRequested, allowed);
        this.componentResults = componentResults;
        this.limitingComponent = limitingComponent;
        this.combinationResult = combinationResult;
    }
    
    @Getter
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComponentResult {
        private boolean allowed;
        private int currentTokens;
        private int capacity;
        private String scope;
    }
    
    @Getter
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CombinationResult {
        private CombinationLogic logic;
        private double overallScore;
        private Map<String, Double> componentScores;
    }
}