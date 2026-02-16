package com.bhuvesh.ratelimiter.monitoring;

import com.bhuvesh.ratelimiter.model.MetricsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class MetricsService {
    
    private final Map<String, KeyMetricsData> keyMetrics = new ConcurrentHashMap<>();
    private final AtomicLong totalAllowedRequests = new AtomicLong(0);
    private final AtomicLong totalDeniedRequests = new AtomicLong(0);
    private final AtomicLong totalBucketCreations = new AtomicLong(0);
    private final AtomicLong totalBucketCleanups = new AtomicLong(0);
    private final AtomicLong totalProcessingTimeMs = new AtomicLong(0);
    private volatile boolean redisConnected = false;
    private ScheduledExecutorService healthCheckExecutor;
    private RedisConnectionFactory redisConnectionFactory;

    private static class KeyMetricsData {
        final AtomicLong allowedRequests = new AtomicLong(0);
        final AtomicLong deniedRequests = new AtomicLong(0);
        final AtomicLong bucketCreations = new AtomicLong(0);
        final AtomicLong totalProcessingTime = new AtomicLong(0);
        volatile long lastAccessTime = System.currentTimeMillis();

        void updateAccessTime() {
            this.lastAccessTime = System.currentTimeMillis();
        }
    }

    @Autowired(required = false)
    public void setRedisConnectionFactory(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @PostConstruct
    public void initialize() {
        healthCheckExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Redis-Health-Check");
            t.setDaemon(true);
            return t;
        });
        
        healthCheckExecutor.scheduleWithFixedDelay(this::checkRedisHealth, 0, 30, TimeUnit.SECONDS);
    }

    private void checkRedisHealth() {
        if (redisConnectionFactory != null) {
            try {
                redisConnectionFactory.getConnection().ping();
                if (!redisConnected) {
                    log.info("Redis connection restored");
                }
                redisConnected = true;
            } catch (Exception e) {
                if (redisConnected) {
                    log.error("Redis connection lost: {}", e.getMessage());
                }
                redisConnected = false;
            }
        }
    }

    @PreDestroy
    public void shutdown() {
        if (healthCheckExecutor != null) {
            healthCheckExecutor.shutdown();
        }
    }

    public void recordAllowedRequest(String key) {
        KeyMetricsData data = keyMetrics.computeIfAbsent(key, k -> new KeyMetricsData());
        data.allowedRequests.incrementAndGet();
        data.updateAccessTime();
        totalAllowedRequests.incrementAndGet();
    }

    public void recordDeniedRequest(String key) {
        KeyMetricsData data = keyMetrics.computeIfAbsent(key, k -> new KeyMetricsData());
        data.deniedRequests.incrementAndGet();
        data.updateAccessTime();
        totalDeniedRequests.incrementAndGet();
    }

    public void recordBucketCreation(String key) {
        KeyMetricsData data = keyMetrics.computeIfAbsent(key, k -> new KeyMetricsData());
        data.bucketCreations.incrementAndGet();
        data.updateAccessTime();
        totalBucketCreations.incrementAndGet();
    }

    public void recordProcessingTime(String key, long processingTimeMs) {
        KeyMetricsData data = keyMetrics.computeIfAbsent(key, k -> new KeyMetricsData());
        data.totalProcessingTime.addAndGet(processingTimeMs);
        data.updateAccessTime();
        totalProcessingTimeMs.addAndGet(processingTimeMs);
        
        if (processingTimeMs > 10) {
            log.warn("Slow rate limit processing detected: key={}, processing_time_ms={}", key, processingTimeMs);
        }
    }

    public MetricsResponse getMetrics() {
        Map<String, MetricsResponse.KeyMetrics> metrics = new ConcurrentHashMap<>();
        
        keyMetrics.forEach((key, data) -> {
            metrics.put(key, new MetricsResponse.KeyMetrics(
                data.allowedRequests.get(),
                data.deniedRequests.get(),
                data.lastAccessTime
            ));
        });

        return new MetricsResponse(
            metrics,
            redisConnected,
            totalAllowedRequests.get(),
            totalDeniedRequests.get()
        );
    }

    public void clearMetrics() {
        keyMetrics.clear();
        totalAllowedRequests.set(0);
        totalDeniedRequests.set(0);
    }
}
