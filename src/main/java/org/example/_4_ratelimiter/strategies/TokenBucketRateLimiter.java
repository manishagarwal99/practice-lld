package org.example._4_ratelimiter.strategies;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class TokenBucketRateLimiter implements RateLimiter {
    private final int capacity;
    private final int refillRate;
    private final Map<String, Bucket> userTokens = new ConcurrentHashMap<>();
    private final Bucket globalTokens;
    private final ScheduledExecutorService scheduler;
    private final long refillIntervalMillis;


    public TokenBucketRateLimiter(int capacity, int refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.refillIntervalMillis = 1000;
        this.globalTokens = new Bucket(capacity);
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        startRefillTask();
    }

    class Bucket {
        private int tokens;
        private final ReentrantLock lock = new ReentrantLock();

        public Bucket(int initialTokens) {
            this.tokens = initialTokens;
        }

        public boolean tryConsume() {
            lock.lock();
            try {
                if (tokens > 0) {
                    tokens--;
                    return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }

        /**
         * Refills the bucket by adding refreshRate tokens without exceeding bucketCapacity.
         */
        public void refill() {
            lock.lock();
            try {
                tokens = Math.min(capacity, tokens + refillRate);
            } finally {
                lock.unlock();
            }
        }
    }

    private void startRefillTask() {
        scheduler.scheduleAtFixedRate(() -> {
            // Refill global bucket.
            globalTokens.refill();
            // Refill each per‑user bucket.
            for (Bucket bucket : userTokens.values()) {
                bucket.refill();
            }
        }, refillIntervalMillis, refillIntervalMillis, TimeUnit.MILLISECONDS);
    }

    @Override
    public boolean allowRequest(String rateLimitKey) {
        if (rateLimitKey != null && !rateLimitKey.isEmpty()) {
            // Use a per‑user bucket (always created with the same key for a given user).
            Bucket bucket = userTokens.computeIfAbsent(rateLimitKey, key -> new Bucket(capacity));
            return bucket.tryConsume();
        } else {
            // Use the global bucket.
            return globalTokens.tryConsume();
        }
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }

    //one approach: simple using last refill time
//    private final Map<String, Long> lastRefillTimestamp = new ConcurrentHashMap<>();

//    @Override
//    public synchronized boolean allowRequest(String userId) {
//        long currentTime = System.currentTimeMillis();
//        lastRefillTimestamp.putIfAbsent(userId, currentTime);
//        tokens.putIfAbsent(userId, capacity);
//        long lastRefill = lastRefillTimestamp.get(userId);
//        long elapsedTime = (currentTime - lastRefill) / 1000;
//        if (elapsedTime > 0) {
//            int newTokens = Math.min(capacity, tokens.get(userId) + (int)(elapsedTime*refillRate));
//            tokens.put(userId, newTokens);
//            lastRefillTimestamp.put(userId, currentTime);
//        }
//        if (tokens.get(userId) > 0) {
//            tokens.put(userId, tokens.get(userId)-1);
//            return true;
//        }
//        return false;
//    }
}
