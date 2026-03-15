package com.bhuvesh.ratelimiter.ratelimit;

public enum RateLimitAlgorithm {
    TOKEN_BUCKET,
    SLIDING_WINDOW,
    FIXED_WINDOW,
    LEAKY_BUCKET,
    COMPOSITE
}
