package com.bhuvesh.ratelimiter.schedule;

/**
 * Types of rate limit schedules.
 */
public enum ScheduleType {
    RECURRING,    // Based on cron expression (e.g., every Monday)
    ONE_TIME,     // Specific time window (e.g., flash sale)
    EVENT_DRIVEN  // Triggered by API (e.g., emergency reduction)
}
