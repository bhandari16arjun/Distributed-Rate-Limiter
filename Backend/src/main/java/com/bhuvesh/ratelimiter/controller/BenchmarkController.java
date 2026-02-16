package com.bhuvesh.ratelimiter.controller;

import com.bhuvesh.ratelimiter.model.BenchmarkRequest;
import com.bhuvesh.ratelimiter.model.BenchmarkResponse;
import com.bhuvesh.ratelimiter.ratelimit.DistributedRateLimiterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/benchmark")
@CrossOrigin(origins = "*")
public class BenchmarkController {

    private final DistributedRateLimiterService rateLimiterService;
    private final ExecutorService benchmarkExecutor;

    public BenchmarkController(DistributedRateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
        this.benchmarkExecutor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "Benchmark-Worker");
            t.setDaemon(true);
            return t;
        });
    }

    @PostMapping("/run")
    public ResponseEntity<BenchmarkResponse> runBenchmark(@Valid @RequestBody BenchmarkRequest request) {
        long startTime = System.nanoTime();
        
        AtomicLong successCount = new AtomicLong(0);
        AtomicLong errorCount = new AtomicLong(0);
        AtomicLong totalRequests = new AtomicLong(0);
        
        int threads = request.getConcurrentThreads();
        CountDownLatch latch = new CountDownLatch(threads);
        
        for (int i = 0; i < threads; i++) {
            final int threadId = i;
            benchmarkExecutor.submit(() -> {
                try {
                    runWorker(request, threadId, successCount, errorCount, totalRequests);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            boolean completed = latch.await(request.getDurationSeconds() + 10, TimeUnit.SECONDS);
            if (!completed) return ResponseEntity.badRequest().body(BenchmarkResponse.error("Benchmark timed out"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.badRequest().body(BenchmarkResponse.error("Benchmark interrupted"));
        }
        
        long endTime = System.nanoTime();
        double duration = (endTime - startTime) / 1_000_000_000.0;
        long total = totalRequests.get();
        
        return ResponseEntity.ok(new BenchmarkResponse(
            total, successCount.get(), errorCount.get(),
            duration, total / duration, 
            total > 0 ? (double) successCount.get() / total * 100.0 : 0.0,
            threads, request.getRequestsPerThread()
        ));
    }

    private void runWorker(BenchmarkRequest req, int id, AtomicLong success, AtomicLong error, AtomicLong total) {
        long limit = req.getRequestsPerThread();
        long start = System.currentTimeMillis();
        long maxMs = req.getDurationSeconds() * 1000L;
        String key = req.getKeyPrefix() + ":" + id;

        for (long i = 0; i < limit && (System.currentTimeMillis() - start < maxMs); i++) {
            try {
                boolean allowed = rateLimiterService.isAllowed(key, req.getTokensPerRequest());
                total.incrementAndGet();
                if (allowed) success.incrementAndGet();
                if (req.getDelayBetweenRequestsMs() > 0) Thread.sleep(req.getDelayBetweenRequestsMs());
            } catch (Exception e) {
                total.incrementAndGet();
                error.incrementAndGet();
            }
        }
    }
}
