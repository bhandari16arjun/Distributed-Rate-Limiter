package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.adaptive.AdaptiveRateLimitEngine;
import com.bhuvesh.ratelimiter.model.RateLimitRequest;
import com.bhuvesh.ratelimiter.model.RateLimitResponse;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import com.bhuvesh.ratelimiter.security.ApiKeyService;
import com.bhuvesh.ratelimiter.security.IpAddressExtractor;
import com.bhuvesh.ratelimiter.security.IpSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * Main controller for rate limiting operations.
 * Handles checking if requests are allowed based on configured limits and security policies.
 */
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

    /**
     * Checks if a request is allowed for the given key and tokens, applying security policies.
     */
    @PostMapping("/check")
    public ResponseEntity<RateLimitResponse> checkRateLimit(
            @Valid @RequestBody RateLimitRequest request,
            HttpServletRequest httpRequest) {
        
        // 1. Extract and validate IP
        String clientIp = ipAddressExtractor.getClientIpAddress(httpRequest);
        if (!ipSecurityService.isIpAllowed(clientIp)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new RateLimitResponse(request.getKey(), request.getTokens(), false));
        }

        // 2. Validate API Key
        if (!apiKeyService.isValidApiKey(request.getApiKey())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new RateLimitResponse(request.getKey(), request.getTokens(), false));
        }

        // 3. Create effective key (IP-based if needed)
        String effectiveKey = ipSecurityService.createIpBasedKey(request.getKey(), clientIp);
        
        log.debug("Rate limit check for effective key: {}, tokens: {}", effectiveKey, request.getTokens());
        
        // 4. Perform rate limit check
        boolean allowed = rateLimiterService.isAllowed(effectiveKey, request.getTokens());
        
        // 5. Record for adaptive engine
        adaptiveEngine.recordTrafficEvent(effectiveKey, request.getTokens(), allowed);
        
        RateLimitResponse response = new RateLimitResponse(
                request.getKey(),
                request.getTokens(),
                allowed
        );
        
        if (allowed) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        return ResponseEntity.ok(java.util.Map.of(
            "status", "UP",
            "redisConnected", rateLimiterService.isUsingRedis(),
            "activeBuckets", rateLimiterService.getActiveBucketCount()
        ));
    }
}
