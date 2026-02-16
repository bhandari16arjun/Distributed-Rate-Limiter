package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.PerformanceBaseline;
import com.bhuvesh.ratelimiter.model.PerformanceRegressionResult;
import com.bhuvesh.ratelimiter.monitoring.PerformanceRegressionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PerformanceController {

    private final PerformanceRegressionService regressionService;

    @PostMapping("/baseline")
    public ResponseEntity<String> storeBaseline(@Valid @RequestBody PerformanceBaseline baseline) {
        regressionService.storeBaseline(baseline);
        return ResponseEntity.ok("Performance baseline stored successfully");
    }

    @PostMapping("/regression/analyze")
    public ResponseEntity<PerformanceRegressionResult> analyzeRegression(@Valid @RequestBody PerformanceBaseline current) {
        return ResponseEntity.ok(regressionService.analyzeRegression(current, null));
    }

    @GetMapping("/history/{testName}")
    public ResponseEntity<List<PerformanceBaseline>> getHistory(@PathVariable String testName) throws IOException {
        return ResponseEntity.ok(regressionService.getHistory(testName));
    }
}
