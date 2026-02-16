package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.adaptive.AdaptiveRateLimitEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adaptive")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdaptiveRateLimitController {

    private final AdaptiveRateLimitEngine adaptiveEngine;

    @GetMapping("/status/{key}")
    public ResponseEntity<AdaptiveRateLimitEngine.AdaptiveStatusInfo> getAdaptiveStatus(@PathVariable String key) {
        return ResponseEntity.ok(adaptiveEngine.getStatus(key));
    }

    @PostMapping("/override/{key}")
    public ResponseEntity<?> setOverride(@PathVariable String key, 
                                        @RequestBody AdaptiveRateLimitEngine.AdaptationOverride override) {
        adaptiveEngine.setOverride(key, override);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/override/{key}")
    public ResponseEntity<?> removeOverride(@PathVariable String key) {
        adaptiveEngine.removeOverride(key);
        return ResponseEntity.ok().build();
    }
}
