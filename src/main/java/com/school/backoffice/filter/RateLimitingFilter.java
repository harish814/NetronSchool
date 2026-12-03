package com.school.backoffice.filter;

import com.school.backoffice.config.RateLimitingConfig;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        String key = getRateLimitKey(request, path);
        
        Bucket bucket = getBucketForPath(path, key);
        
        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Rate limit exceeded\", \"retryAfter\": \"" + 
                    bucket.getAvailableTokens() + "\"}");
        }
    }

    private String getRateLimitKey(HttpServletRequest request, String path) {
        String ip = request.getRemoteAddr();
        String user = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
        return path + ":" + user + ":" + ip;
    }

    private Bucket getBucketForPath(String path, String key) {
        return buckets.computeIfAbsent(key, k -> {
            if (path.startsWith("/api/auth/")) {
                return RateLimitingConfig.createAuthBucket();
            } else if (path.startsWith("/api/question-paper-generation/generate")) {
                return RateLimitingConfig.createGenerationBucket();
            } else {
                return RateLimitingConfig.createApiBucket();
            }
        });
    }
}
