package com.bhuvesh.ratelimiter.ratelimit;

import com.bhuvesh.ratelimiter.model.CompositeRateLimitResponse;
import com.bhuvesh.ratelimiter.model.CompositeRateLimitResponse.ComponentResult;
import com.bhuvesh.ratelimiter.model.CompositeRateLimitResponse.CombinationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CompositeRateLimiterService {
    
    private final DistributedRateLimiterService rateLimiterService;
    
    public CompositeRateLimiterService(DistributedRateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }
    
    public CompositeRateLimitResponse checkCompositeRateLimit(String key, int tokens, CompositeRateLimitConfig config) {
        if (config == null) {
            boolean allowed = rateLimiterService.isAllowed(key, tokens);
            return createSimpleCompositeResponse(key, tokens, allowed);
        }
        
        List<LimitComponent> components = new ArrayList<>(); // Logic to create components from config
        CompositeRateLimiter compositeRateLimiter = new CompositeRateLimiter(components, config.getCombinationLogic());
        
        Map<String, ComponentResult> componentResults = new HashMap<>();
        boolean allowed = compositeRateLimiter.tryConsume(tokens);
        
        return new CompositeRateLimitResponse(
            key, tokens, allowed, componentResults, null, null
        );
    }
    
    private CompositeRateLimitResponse createSimpleCompositeResponse(String key, int tokens, boolean allowed) {
        Map<String, ComponentResult> componentResults = new HashMap<>();
        componentResults.put("default", new ComponentResult(allowed, allowed ? tokens : 0, tokens, "PRIMARY"));
        
        CombinationResult combinationResult = new CombinationResult(
            CombinationLogic.ALL_MUST_PASS, 
            allowed ? 1.0 : 0.0, 
            Map.of("default", allowed ? 1.0 : 0.0)
        );
        
        return new CompositeRateLimitResponse(
            key, tokens, allowed, componentResults, allowed ? null : "default", combinationResult
        );
    }
}
