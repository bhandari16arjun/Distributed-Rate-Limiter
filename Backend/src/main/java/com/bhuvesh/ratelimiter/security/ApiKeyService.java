package com.bhuvesh.ratelimiter.security;

import com.bhuvesh.ratelimiter.config.SecurityConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final SecurityConfiguration securityConfiguration;

    /**
     * Validates an API key if API key authentication is enabled.
     */
    public boolean isValidApiKey(String apiKey) {
        if (!securityConfiguration.getApiKeys().isEnabled()) {
            return true;
        }

        if (!StringUtils.hasText(apiKey)) {
            return false;
        }

        return securityConfiguration.getApiKeys().getValidKeys().contains(apiKey);
    }

    public boolean isApiKeyRequired() {
        return securityConfiguration.getApiKeys().isEnabled();
    }
}
