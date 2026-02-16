package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for admin limit updates.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLimitResponse {
    private boolean success;
    private String key;
    private RateLimitConfig updatedConfig;
    private String message;
}
