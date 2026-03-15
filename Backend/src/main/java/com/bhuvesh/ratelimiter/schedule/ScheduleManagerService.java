package com.bhuvesh.ratelimiter.schedule;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing scheduled rate limit configurations.
 */
@Service
@Slf4j
public class ScheduleManagerService {
    
    private final Map<String, RateLimitSchedule> schedules = new ConcurrentHashMap<>();
    private final Map<String, RateLimitConfig> activeScheduleConfigs = new ConcurrentHashMap<>();
    
    /**
     * Evaluate schedules every minute to update active configurations.
     */
    @Scheduled(fixedRate = 60000)
    public void evaluateSchedules() {
        Instant now = Instant.now();
        List<RateLimitSchedule> active = findActiveSchedules(now);
        
        activeScheduleConfigs.clear();
        for (RateLimitSchedule schedule : active) {
            if (schedule.getActiveLimits() != null) {
                activeScheduleConfigs.put(schedule.getKeyPattern(), schedule.getActiveLimits());
            }
        }
        log.debug("Evaluated schedules: {} currently active", active.size());
    }
    
    public List<RateLimitSchedule> findActiveSchedules() {
        return findActiveSchedules(Instant.now());
    }
    
    public List<RateLimitSchedule> findActiveSchedules(Instant time) {
        List<RateLimitSchedule> active = new ArrayList<>();
        for (RateLimitSchedule schedule : schedules.values()) {
            if (schedule.isEnabled() && isScheduleActive(schedule, time)) {
                active.add(schedule);
            }
        }
        active.sort(Comparator.comparingInt(RateLimitSchedule::getPriority).reversed());
        return active;
    }
    
    private boolean isScheduleActive(RateLimitSchedule schedule, Instant time) {
        switch (schedule.getType()) {
            case ONE_TIME:
            case EVENT_DRIVEN:
                return (schedule.getStartTime() != null && schedule.getEndTime() != null) &&
                       !time.isBefore(schedule.getStartTime()) && time.isBefore(schedule.getEndTime());
            case RECURRING:
                return isRecurringActive(schedule, time);
            default:
                return false;
        }
    }
    
    private boolean isRecurringActive(RateLimitSchedule schedule, Instant time) {
        if (schedule.getCronExpression() == null) return false;
        try {
            CronExpression cron = CronExpression.parse(schedule.getCronExpression());
            ZonedDateTime zonedTime = time.atZone(schedule.getTimezone());
            ZonedDateTime next = cron.next(zonedTime);
            return next != null && java.time.Duration.between(zonedTime, next).toMinutes() == 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    public RateLimitConfig getActiveConfig(String key) {
        RateLimitConfig config = activeScheduleConfigs.get(key);
        if (config != null) return config;
        
        for (Map.Entry<String, RateLimitConfig> entry : activeScheduleConfigs.entrySet()) {
            if (matchesPattern(key, entry.getKey())) return entry.getValue();
        }
        return null;
    }
    
    private boolean matchesPattern(String key, String pattern) {
        if (pattern.equals("*")) return true;
        String regex = pattern.replace(".", "\\.").replace("*", ".*");
        return key.matches("^" + regex + "$");
    }
    
    public void createSchedule(RateLimitSchedule schedule) {
        schedules.put(schedule.getName(), schedule);
        log.info("Created schedule: {}", schedule.getName());
        evaluateSchedules(); // Force refresh
    }
    
    public void deleteSchedule(String name) {
        schedules.remove(name);
        log.info("Deleted schedule: {}", name);
        evaluateSchedules();
    }
    
    public List<RateLimitSchedule> getAllSchedules() {
        return new ArrayList<>(schedules.values());
    }
}