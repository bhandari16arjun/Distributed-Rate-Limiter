package com.bhuvesh.ratelimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Response model for listing all admin keys.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminKeysResponse {
    private List<AdminKeyStats> keys;
    private int totalKeys;
    private int activeKeys;
}
