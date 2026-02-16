package com.bhuvesh.ratelimiter.schedule;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration for gradual transitions between rate limit levels.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransitionConfig {
    private int rampUpMinutes = 0;
    private int rampDownMinutes = 0;
}
