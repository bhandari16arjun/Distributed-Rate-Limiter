package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.schedule.ScheduleType;
import com.bhuvesh.ratelimiter.schedule.TransitionConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Request model for creating or updating a rate limit schedule.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequest {
    private String name;
    private String keyPattern;
    private ScheduleType type;
    private String cronExpression;
    private String timezone;
    private Instant startTime;
    private Instant endTime;
    private LimitsConfig limits;
    private LimitsConfig fallbackLimits;
    private TransitionConfig transition;
    private Integer priority;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LimitsConfig {
        private Integer capacity;
        private Integer refillRate;
        private String algorithm;
    }
}
