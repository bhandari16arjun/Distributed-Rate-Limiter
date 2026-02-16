package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.EmergencyScheduleRequest;
import com.bhuvesh.ratelimiter.model.ScheduleRequest;
import com.bhuvesh.ratelimiter.model.ScheduleResponse;
import com.bhuvesh.ratelimiter.ratelimit.RateLimitConfig;
import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import com.bhuvesh.ratelimiter.schedule.RateLimitSchedule;
import com.bhuvesh.ratelimiter.schedule.ScheduleManagerService;
import com.bhuvesh.ratelimiter.schedule.ScheduleType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ratelimit/schedule")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleController {
    
    private final ScheduleManagerService scheduleManager;
    
    @PostMapping
    public ResponseEntity<String> createSchedule(@RequestBody ScheduleRequest request) {
        RateLimitSchedule schedule = convertToSchedule(request);
        scheduleManager.createSchedule(schedule);
        return ResponseEntity.ok("Schedule created successfully");
    }
    
    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getSchedules() {
        List<RateLimitSchedule> all = scheduleManager.getAllSchedules();
        List<RateLimitSchedule> active = scheduleManager.findActiveSchedules();
        
        return ResponseEntity.ok(all.stream()
            .map(s -> ScheduleResponse.from(s, active.contains(s)))
            .collect(Collectors.toList()));
    }
    
    @DeleteMapping("/{name}")
    public ResponseEntity<String> deleteSchedule(@PathVariable String name) {
        scheduleManager.deleteSchedule(name);
        return ResponseEntity.ok("Schedule deleted successfully");
    }

    @PostMapping("/emergency")
    public ResponseEntity<String> createEmergencySchedule(@RequestBody EmergencyScheduleRequest request) {
        RateLimitSchedule schedule = RateLimitSchedule.builder()
            .name(request.getName() != null ? request.getName() : "emergency-" + System.currentTimeMillis())
            .keyPattern(request.getKeyPattern() != null ? request.getKeyPattern() : "*")
            .type(ScheduleType.EVENT_DRIVEN)
            .startTime(Instant.now())
            .endTime(Instant.now().plus(request.getDurationValue()))
            .activeLimits(new RateLimitConfig(request.getCapacity(), request.getRefillRate()))
            .priority(1000)
            .enabled(true)
            .build();
            
        scheduleManager.createSchedule(schedule);
        return ResponseEntity.ok("Emergency schedule created successfully");
    }
    
    private RateLimitSchedule convertToSchedule(ScheduleRequest request) {
        return RateLimitSchedule.builder()
            .name(request.getName())
            .keyPattern(request.getKeyPattern())
            .type(request.getType())
            .cronExpression(request.getCronExpression())
            .timezone(request.getTimezone() != null ? ZoneId.of(request.getTimezone()) : ZoneId.of("UTC"))
            .startTime(request.getStartTime())
            .endTime(request.getEndTime())
            .priority(request.getPriority() != null ? request.getPriority() : 0)
            .activeLimits(request.getLimits() != null ? 
                new RateLimitConfig(request.getLimits().getCapacity(), 
                                   request.getLimits().getRefillRate(), 
                                   60000, 
                                   request.getLimits().getAlgorithm() != null ? 
                                       RateLimitAlgorithm.valueOf(request.getLimits().getAlgorithm().toUpperCase()) : 
                                       RateLimitAlgorithm.TOKEN_BUCKET) : null)
            .transition(request.getTransition())
            .enabled(true)
            .build();
    }
}
