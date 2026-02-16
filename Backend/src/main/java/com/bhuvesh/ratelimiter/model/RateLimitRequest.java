package com.bhuvesh.ratelimiter.model;

import com.bhuvesh.ratelimiter.ratelimit.RateLimitAlgorithm;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitRequest {
    @NotBlank(message = "Key cannot be blank")
    private String key;
    
    @NotNull(message = "Tokens must be specified")
    @Min(value = 1, message = "Tokens must be at least 1")
    private Integer tokens = 1;
    
    private String apiKey;
    
    private RateLimitAlgorithm algorithm;

    public RateLimitRequest(String key, Integer tokens) {
        this.key = key;
        this.tokens = tokens;
    }
}
