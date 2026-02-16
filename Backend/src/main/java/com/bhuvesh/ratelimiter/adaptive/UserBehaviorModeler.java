package com.bhuvesh.ratelimiter.adaptive;

import org.springframework.stereotype.Component;

@Component
public class UserBehaviorModeler {

    public void recordRequest(String key, int tokens, boolean allowed) {
        // Record for behavior modeling
    }

    public UserBehavior getCurrentBehavior(String key) {
        return UserBehavior.builder()
            .averageRequestRate(1.5)
            .burstiness(1.2)
            .sessionDuration(300.0)
            .anomalyScore(0.05)
            .build();
    }
}