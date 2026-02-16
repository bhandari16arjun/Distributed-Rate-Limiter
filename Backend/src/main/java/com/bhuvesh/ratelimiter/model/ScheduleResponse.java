package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.schedule.RateLimitSchedule;
import com.bhuvesh.ratelimiter.schedule.ScheduleType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Response model for schedule information.
 */
@Data
@Builder
public class ScheduleResponse {
    private String name;
    private String keyPattern;
    private ScheduleType type;
    private boolean active;
    private boolean enabled;
    private Instant startTime;
    private Instant endTime;
    private int priority;

    public static ScheduleResponse from(RateLimitSchedule schedule, boolean active) {
        return ScheduleResponse.builder()
                .name(schedule.getName())
                .keyPattern(schedule.getKeyPattern())
                .type(schedule.getType())
                .active(active)
                .enabled(schedule.isEnabled())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .priority(schedule.getPriority())
                .build();
    }
}
