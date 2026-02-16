package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Duration;

/**
 * Request model for emergency rate limit adjustments.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyScheduleRequest {
    private String name;
    private String keyPattern;
    private Integer capacity;
    private Integer refillRate;
    private String duration; // ISO-8601 duration format (e.g., PT1H)

    public Duration getDurationValue() {
        return duration != null ? Duration.parse(duration) : Duration.ofHours(1);
    }
}
