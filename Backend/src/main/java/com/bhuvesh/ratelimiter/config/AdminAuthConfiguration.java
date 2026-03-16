package com.bhuvesh.ratelimiter.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Basic Authentication interceptor to protect the sensitive /api/admin endpoints.
 */
@Configuration
public class AdminAuthConfiguration implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Protect all sensitive management endpoints
        registry.addInterceptor(new AdminAuthInterceptor())
                .addPathPatterns("/api/admin/**", "/api/ratelimit/config/**");
    }

    private static class AdminAuthInterceptor implements HandlerInterceptor {
        
        private static final String ADMIN_USER = "admin";
        private static final String ADMIN_PASS = "admin123";

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            // Allow OPTIONS requests for CORS preflight
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                return true;
            }

            String authHeader = request.getHeader("Authorization");
            
            if (authHeader != null && authHeader.startsWith("Basic ")) {
                String base64 = authHeader.substring(6);
                String credentials = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
                String[] parts = credentials.split(":", 2);
                
                if (parts.length == 2 && ADMIN_USER.equals(parts[0]) && ADMIN_PASS.equals(parts[1])) {
                    return true;
                }
            }

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader("WWW-Authenticate", "Basic realm=\"Admin\"");
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Admin credentials required\"}");
            response.setContentType("application/json");
            return false;
        }
    }
}