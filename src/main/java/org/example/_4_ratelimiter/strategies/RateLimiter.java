package org.example._4_ratelimiter.strategies;

public interface RateLimiter {
    boolean allowRequest(String userId);
}
