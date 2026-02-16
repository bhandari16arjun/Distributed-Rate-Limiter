package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserBehavior {
    private final double averageRequestRate;
    private final double burstiness;
    private final double sessionDuration;
    private final TimeOfDayPattern timeOfDayPattern;
    private final double anomalyScore;

    @Getter
    @Builder
    public static class TimeOfDayPattern {
        private final int peakHour;
        private final int offPeakHour;
        private final double peakToOffPeakRatio;
    }
}