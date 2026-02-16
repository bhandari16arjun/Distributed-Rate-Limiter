package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitResponse {
    private String key;
    private int tokensRequested;
    private boolean allowed;
}
