package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.CombinationLogic;
import lombok.Getter;
import lombok.ToString;
import java.util.Map;

/**
 * Extended response for composite rate limiting that includes details
 * about individual component results and combination logic.
 */
@Getter
@ToString(callSuper = true)
public class CompositeRateLimitResponse extends RateLimitResponse {
    
    private final Map<String, ComponentResult> componentResults;
    private final String limitingComponent;
    private final CombinationResult combinationResult;
    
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
    public static class ComponentResult {
        private final boolean allowed;
        private final int currentTokens;
        private final int capacity;
        private final String scope;
    }
    
    @Getter
    @ToString
    @AllArgsConstructor
    public static class CombinationResult {
        private final CombinationLogic logic;
        private final double overallScore;
        private final Map<String, Double> componentScores;
    }
}
