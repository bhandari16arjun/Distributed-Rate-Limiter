package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.adaptive.AdaptiveRateLimitEngine;
import com.bhuvesh.ratelimiter.model.RateLimitRequest;
import com.bhuvesh.ratelimiter.model.RateLimitResponse;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import com.bhuvesh.ratelimiter.security.ApiKeyService;
import com.bhuvesh.ratelimiter.security.IpAddressExtractor;
import com.bhuvesh.ratelimiter.security.IpSecurityService;
import com.bhuvesh.ratelimiter.monitoring.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ratelimit")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class RateLimitController {

    private final DistributedRateLimiterService rateLimiterService;
    private final AdaptiveRateLimitEngine adaptiveEngine;
    private final ApiKeyService apiKeyService;
    private final IpSecurityService ipSecurityService;
    private final IpAddressExtractor ipAddressExtractor;
    private final MetricsService metricsService;

    @PostMapping("/check")
    public ResponseEntity<RateLimitResponse> checkRateLimit(
            @Valid @RequestBody RateLimitRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = ipAddressExtractor.getClientIpAddress(httpRequest);
        if (!ipSecurityService.isIpAllowed(clientIp)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new RateLimitResponse(request.getKey(), request.getTokens(), false));
        }

        if (!apiKeyService.isValidApiKey(request.getApiKey())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new RateLimitResponse(request.getKey(), request.getTokens(), false));
        }

        String effectiveKey = ipSecurityService.createIpBasedKey(request.getKey(), clientIp);
        boolean allowed = rateLimiterService.isAllowed(effectiveKey, request.getTokens());
        adaptiveEngine.recordTrafficEvent(effectiveKey, request.getTokens(), allowed);
        
        RateLimitResponse response = new RateLimitResponse(request.getKey(), request.getTokens(), allowed);
        return allowed ? ResponseEntity.ok(response) : ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        boolean connected = rateLimiterService.isUsingRedis();
        return ResponseEntity.ok(java.util.Map.of(
            "status", connected ? "UP" : "DEGRADED",
            "redisConnected", connected,
            "activeBuckets", connected ? rateLimiterService.getActiveBucketCount() : 0,
            "timestamp", System.currentTimeMillis()
        ));
    }
}