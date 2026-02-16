package com.bhuvesh.ratelimiter.adaptive;

import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Getter
@Builder
public class TrafficPattern {
    private final String key;
    private final SeasonalityInfo seasonality;
    private final TrendInfo trend;
    private final VolatilityMetrics volatility;
    private final List<TrafficPrediction> predictedNext24h;
    private final double confidence;

    @Getter
    @Builder
    public static class SeasonalityInfo {
        private final boolean detected;
        private final String pattern; // DAILY, WEEKLY, MONTHLY
        private final double strength;
    }

    @Getter
    @Builder
    public static class TrendInfo {
        private final String direction; // INCREASING, DECREASING, STABLE
        private final double slope;
        private final double confidence;
    }

    @Getter
    @Builder
    public static class VolatilityMetrics {
        private final double standardDeviation;
        private final double coefficientOfVariation;
        private final String volatilityLevel; // LOW, MEDIUM, HIGH
    }

    @Getter
    @Builder
    public static class TrafficPrediction {
        private final long timestamp;
        private final double predictedRate;
        private final double confidence;
    }
}