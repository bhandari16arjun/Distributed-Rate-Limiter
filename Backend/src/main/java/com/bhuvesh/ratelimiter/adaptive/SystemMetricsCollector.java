package com.bhuvesh.ratelimiter.adaptive;

import org.springframework.stereotype.Component;
import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;

@Component
public class SystemMetricsCollector {
    
    private final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    public SystemHealth getCurrentHealth() {
        return SystemHealth.builder()
            .cpuUtilization(osBean.getSystemCpuLoad())
            .memoryUtilization(calculateMemoryUtilization())
            .responseTimeP95(150.0) // Mock value
            .errorRate(0.001) // Mock value
            .redisHealthy(true)
            .build();
    }

    private double calculateMemoryUtilization() {
        long total = osBean.getTotalPhysicalMemorySize();
        long free = osBean.getFreePhysicalMemorySize();
        return (double) (total - free) / total;
    }
}