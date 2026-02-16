package com.bhuvesh.ratelimiter.ratelimit;

import lombok.Getter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Composite rate limiter that combines multiple rate limiting algorithms
 * with configurable combination logic.
 */
@Getter
public class CompositeRateLimiter implements RateLimiter {
    
    private final List<LimitComponent> components;
    private final CombinationLogic combinationLogic;
    private final Map<String, Double> componentWeights;
    
    public CompositeRateLimiter(List<LimitComponent> components, CombinationLogic combinationLogic) {
        if (components == null || components.isEmpty()) {
            throw new IllegalArgumentException("Composite rate limiter must have at least one component");
        }
        
        this.components = new ArrayList<>(components);
        this.combinationLogic = combinationLogic;
        this.componentWeights = components.stream()
                .collect(Collectors.toMap(LimitComponent::getName, LimitComponent::getWeight));
        
        if (combinationLogic == CombinationLogic.PRIORITY_BASED) {
            this.components.sort(Comparator.comparingInt(LimitComponent::getPriority).reversed());
        }
    }
    
    @Override
    public boolean tryConsume(int tokens) {
        switch (combinationLogic) {
            case ALL_MUST_PASS: return tryConsumeAllMustPass(tokens);
            case ANY_CAN_PASS: return tryConsumeAnyCanPass(tokens);
            case WEIGHTED_AVERAGE: return tryConsumeWeightedAverage(tokens);
            case PRIORITY_BASED: return tryConsumePriorityBased(tokens);
            default: return tryConsumeAllMustPass(tokens);
        }
    }
    
    private boolean tryConsumeAllMustPass(int tokens) {
        for (LimitComponent component : components) {
            if (component.getCurrentTokens() < tokens) return false;
        }
        components.forEach(c -> c.tryConsume(tokens));
        return true;
    }
    
    private boolean tryConsumeAnyCanPass(int tokens) {
        for (LimitComponent component : components) {
            if (component.tryConsume(tokens)) return true;
        }
        return false;
    }
    
    private boolean tryConsumeWeightedAverage(int tokens) {
        double totalWeight = 0.0;
        double weightedScore = 0.0;
        for (LimitComponent component : components) {
            totalWeight += component.getWeight();
            if (component.getCurrentTokens() >= tokens) weightedScore += component.getWeight();
        }
        boolean allowed = (weightedScore / totalWeight) >= 0.5;
        if (allowed) {
            components.stream().filter(c -> c.getCurrentTokens() >= tokens).forEach(c -> c.tryConsume(tokens));
        }
        return allowed;
    }
    
    private boolean tryConsumePriorityBased(int tokens) {
        for (LimitComponent component : components) {
            if (!component.tryConsume(tokens)) return false;
        }
        return true;
    }
    
    @Override
    public int getCurrentTokens() {
        return components.stream().mapToInt(LimitComponent::getCurrentTokens).min().orElse(0);
    }
    
    @Override
    public int getCapacity() {
        return components.stream().mapToInt(c -> c.getRateLimiter().getCapacity()).min().orElse(0);
    }
    
    @Override
    public int getRefillRate() {
        return (int) components.stream().mapToInt(c -> c.getRateLimiter().getRefillRate()).average().orElse(0);
    }
    
    @Override
    public long getLastRefillTime() {
        return components.stream().mapToLong(c -> c.getRateLimiter().getLastRefillTime()).max().orElse(System.currentTimeMillis());
    }
}
