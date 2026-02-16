package com.bhuvesh.ratelimiter.schedule;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.ZoneId;

/**
 * Entity representing a scheduled rate limit configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitSchedule {
    private String name;
    private String keyPattern;
    private ScheduleType type;
    private String cronExpression;
    @Builder.Default
    private ZoneId timezone = ZoneId.of("UTC");
    private Instant startTime;
    private Instant endTime;
    private RateLimitConfig activeLimits;
    private RateLimitConfig fallbackLimits;
    private TransitionConfig transition;
    @Builder.Default
    private int priority = 0;
    @Builder.Default
    private boolean enabled = true;
}
