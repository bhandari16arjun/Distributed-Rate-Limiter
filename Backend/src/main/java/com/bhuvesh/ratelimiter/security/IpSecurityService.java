package com.bhuvesh.ratelimiter.security;

import com.bhuvesh.ratelimiter.config.SecurityConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class IpSecurityService {

    private final SecurityConfiguration securityConfiguration;

    /**
     * Checks if an IP address is allowed based on whitelist/blacklist configuration.
     */
    public boolean isIpAllowed(String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            return false;
        }

        if (securityConfiguration.getIp().getBlacklist().contains(ipAddress)) {
            return false;
        }

        if (!securityConfiguration.getIp().getWhitelist().isEmpty()) {
            return securityConfiguration.getIp().getWhitelist().contains(ipAddress);
        }

        return true;
    }

    /**
     * Creates a rate limiting key that includes the IP address for IP-based rate limiting.
     */
    public String createIpBasedKey(String originalKey, String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            return originalKey;
        }
        return "ip:" + ipAddress + ":" + originalKey;
    }
}
