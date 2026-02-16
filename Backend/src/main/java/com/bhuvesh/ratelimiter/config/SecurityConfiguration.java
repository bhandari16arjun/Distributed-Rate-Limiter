package com.bhuvesh.ratelimiter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "ratelimiter.security")
@Data
public class SecurityConfiguration {

    private ApiKeys apiKeys = new ApiKeys();
    private Ip ip = new Ip();
    private String maxRequestSize = "1MB";
    private Headers headers = new Headers();

    @Data
    public static class ApiKeys {
        private boolean enabled = true;
        private List<String> validKeys = new ArrayList<>();
    }

    @Data
    public static class Ip {
        private List<String> whitelist = new ArrayList<>();
        private List<String> blacklist = new ArrayList<>();
    }

    @Data
    public static class Headers {
        private boolean enabled = true;
    }
}
