package org.example._4_ratelimiter;

import org.example._4_ratelimiter.strategies.RateLimiter;
import org.example._4_ratelimiter.strategies.RateLimiterFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RateLimiterService {
    private final Map<String, RateLimiter> userRateLimiters = new ConcurrentHashMap<>();
    private final Executor executor = Executors.newFixedThreadPool(10);

    public void registerUser(String userId, String algorithm, int maxRequests, long windowSizeSeconds) {
        userRateLimiters.put(userId, RateLimiterFactory.createRateLimiter(algorithm, maxRequests, windowSizeSeconds * 1000));
    }

    public CompletableFuture<Boolean> allowRequest(String rateLimitKey) {
        RateLimiter rateLimiter = userRateLimiters.get(rateLimitKey);
        return CompletableFuture.supplyAsync(() -> {
            boolean allowed = rateLimiter.allowRequest(rateLimitKey);
            if (allowed) {
                System.out.printf("Request with key [%s]: ✅ Allowed%n", rateLimitKey);
            } else {
                System.out.printf("Request with key [%s]: ❌ Blocked%n", rateLimitKey);
            }
            return allowed;
        }, executor);
    }

//    public boolean allowRequest(String userId) {
//        RateLimiter rateLimiter = userRateLimiters.get(userId);
//        if (rateLimiter == null) throw new IllegalArgumentException("User not registered");
//        return rateLimiter.allowRequest(userId);
//    }
}