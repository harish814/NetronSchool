package com.school.backoffice.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class RateLimitingConfig {

    @Bean
    public Map<String, Bucket> rateLimitBuckets() {
        return new ConcurrentHashMap<>();
    }

    public static Bucket createBucket(int capacity, int refillTokens, Duration refillDuration) {
        Bandwidth limit = Bandwidth.classic(capacity, Refill.greedy(refillTokens, refillDuration));
        return Bucket.builder().addLimit(limit).build();
    }

    public static Bucket createApiBucket() {
        return createBucket(1000, 100, Duration.ofMinutes(1));
    }

    public static Bucket createAuthBucket() {
        return createBucket(10, 5, Duration.ofMinutes(1));
    }

    public static Bucket createGenerationBucket() {
        return createBucket(20, 5, Duration.ofMinutes(1));
    }
}
