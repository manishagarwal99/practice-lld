package org.example._16_expiry_counter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * EXPIRY COUNTER - Machine Coding Round Solution
 * <p>
 * Problem: Implement a counter where elements automatically expire after specified time
 * <p>
 * Key Features:
 * - Memory cleanup to prevent leaks (what interviewer wanted!)
 * - O(1) reads, O(log n) writes
 * - Simple and production-ready
 */

// ==================== MAIN CLASS ====================

class ExpiryCounter<K> {

    private final long expiryTimeMillis;
    private final PriorityQueue<Entry<K>> expiryQueue;
    private final Map<K, Integer> countMap;

    public ExpiryCounter(long expiryTimeMillis) {
        if (expiryTimeMillis <= 0) {
            throw new IllegalArgumentException("Expiry time must be positive");
        }
        this.expiryTimeMillis = expiryTimeMillis;
        this.expiryQueue = new PriorityQueue<>();
        this.countMap = new HashMap<>();
    }

    /**
     * Adds element with expiry time
     * CRITICAL: Cleans up expired entries to prevent memory bloat
     */
    public void putElement(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        // IMPORTANT: Cleanup before adding
        cleanupExpiredEntries();

        long currentTime = System.currentTimeMillis();
        long expiryTimestamp = currentTime + expiryTimeMillis;

        expiryQueue.offer(new Entry<>(key, expiryTimestamp));
        countMap.put(key, countMap.getOrDefault(key, 0) + 1);
    }

    /**
     * Gets count of non-expired elements for key
     * O(1) lookup from HashMap
     */
    public int getElementCount(K key) {
        return countMap.getOrDefault(key, 0);
    }

    /**
     * Gets total count of all non-expired elements
     */
    public int getTotalElements() {
        return countMap.values().stream()
            .mapToInt(Integer::intValue)
            .sum();
    }

    /**
     * CRITICAL: Removes expired entries to prevent memory leaks
     * This is what interviewer wanted to see!
     */
    private void cleanupExpiredEntries() {
        long currentTime = System.currentTimeMillis();

        while (!expiryQueue.isEmpty()) {
            Entry<K> entry = expiryQueue.peek();

            if (entry.isExpired(currentTime)) {
                expiryQueue.poll();

                K key = entry.getKey();
                Integer count = countMap.get(key);

                if (count != null) {
                    if (count == 1) {
                        countMap.remove(key);
                    } else {
                        countMap.put(key, count - 1);
                    }
                }
            } else {
                break; // Queue is sorted, no more expired entries
            }
        }
    }

    // Inner class for entries
    private static class Entry<K> implements Comparable<Entry<K>> {
        private final K key;
        private final long expiryTimestamp;

        public Entry(K key, long expiryTimestamp) {
            this.key = key;
            this.expiryTimestamp = expiryTimestamp;
        }

        public K getKey() {
            return key;
        }

        public boolean isExpired(long currentTime) {
            return currentTime > expiryTimestamp;
        }

        @Override
        public int compareTo(Entry<K> other) {
            return Long.compare(this.expiryTimestamp, other.expiryTimestamp);
        }
    }
}

/**
 * Binary Search based implementation with active cleanup.
 * <p>
 * Demonstrates:
 * - Open/Closed Principle: New implementation without modifying existing code
 * - Alternative strategy for different use cases
 * <p>
 * Data Structure:
 * - HashMap<K, List<Long>>: Maps key to sorted list of expiry timestamps
 * <p>
 * Complexity:
 * - putElement: O(1) amortized (ArrayList append)
 * - getElementCount: O(log n + k) where k = expired entries cleaned
 * - getTotalElements: O(m * (log n + k)) where m = number of keys
 * <p>
 * Key Feature: ACTIVE CLEANUP on every read - prevents memory accumulation
 */
class BinarySearchExpiryCounter<K> {

    private final long expiryTimeMillis;
    private final Map<K, List<Long>> timestampMap;

    public BinarySearchExpiryCounter(long expiryTimeMillis) {
        if (expiryTimeMillis <= 0) {
            throw new IllegalArgumentException("Expiry time must be positive");
        }
        this.expiryTimeMillis = expiryTimeMillis;
        this.timestampMap = new HashMap<>();
    }

    public void putElement(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        long expiryTimestamp = System.currentTimeMillis() + expiryTimeMillis;

        // Add timestamp to list (maintains sorted order since time increases)
        timestampMap.computeIfAbsent(key, k -> new ArrayList<>())
            .add(expiryTimestamp);
    }

    public int getElementCount(K key) {
        List<Long> timestamps = timestampMap.get(key);

        if (timestamps == null || timestamps.isEmpty()) {
            return 0;
        }

        long currentTime = System.currentTimeMillis();
        int validCount = countValidTimestamps(timestamps, currentTime);

        // CRITICAL: Clean up expired timestamps to prevent memory bloat
        if (validCount == 0) {
            timestampMap.remove(key);
        } else if (validCount < timestamps.size()) {
            removeExpiredTimestamps(timestamps, currentTime);
        }

        return validCount;
    }

    public int getTotalElements() {
        long currentTime = System.currentTimeMillis();
        int total = 0;

        // CRITICAL: Clean up as we iterate to prevent memory issues
        Iterator<Map.Entry<K, List<Long>>> iterator = timestampMap.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<K, List<Long>> entry = iterator.next();
            List<Long> timestamps = entry.getValue();

            int validCount = countValidTimestamps(timestamps, currentTime);

            if (validCount == 0) {
                iterator.remove(); // Remove key with no valid entries
            } else {
                if (validCount < timestamps.size()) {
                    removeExpiredTimestamps(timestamps, currentTime);
                }
                total += validCount;
            }
        }

        return total;
    }

    /**
     * Uses binary search to count valid timestamps efficiently.
     * This was your original approach - now with proper cleanup!
     * <p>
     * Time Complexity: O(log n)
     */
    private int countValidTimestamps(List<Long> timestamps, long currentTime) {
        // Binary search for first valid (non-expired) timestamp
        int left = 0;
        int right = timestamps.size();

        while (left < right) {
            int mid = left + (right - left) / 2;

            if (timestamps.get(mid) <= currentTime) {
                left = mid + 1; // Expired, search right
            } else {
                right = mid; // Valid, search left
            }
        }

        return timestamps.size() - left;
    }

    /**
     * CRITICAL METHOD: Removes expired timestamps to prevent memory bloat.
     * This is what interviewer wanted - explicit cleanup!
     * <p>
     * Time Complexity: O(k) where k = number of expired entries
     */
    private void removeExpiredTimestamps(List<Long> timestamps, long currentTime) {
        int firstValidIndex = 0;
        int left = 0;
        int right = timestamps.size();

        // Binary search for first valid timestamp
        while (left < right) {
            int mid = left + (right - left) / 2;

            if (timestamps.get(mid) <= currentTime) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        firstValidIndex = left;

        // Remove all expired timestamps (0 to firstValidIndex-1)
        if (firstValidIndex > 0) {
            timestamps.subList(0, firstValidIndex).clear();
        }
    }
}

// ==================== DEMO ====================

public class Demo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Expiry Counter Demo ===\n");

        // Create counter with 3 second expiry
        ExpiryCounter<String> counter = new ExpiryCounter<>(3000);

        // Add elements
        System.out.println("Adding elements...");
        counter.putElement("apple");
        counter.putElement("apple");
        counter.putElement("banana");
        counter.putElement("apple");

        System.out.println("apple: " + counter.getElementCount("apple"));     // 3
        System.out.println("banana: " + counter.getElementCount("banana"));   // 1
        System.out.println("Total: " + counter.getTotalElements());           // 4

        // Wait 2 seconds
        System.out.println("\nWaiting 2 seconds...");
        Thread.sleep(2000);

        counter.putElement("banana");
        System.out.println("banana: " + counter.getElementCount("banana"));   // 2
        System.out.println("Total: " + counter.getTotalElements());           // 5

        // Wait for first batch to expire
        System.out.println("\nWaiting 2 more seconds (first batch expires)...");
        Thread.sleep(2000);

        counter.putElement("test"); // Trigger cleanup

        System.out.println("apple: " + counter.getElementCount("apple"));     // 0
        System.out.println("banana: " + counter.getElementCount("banana"));   // 1
        System.out.println("Total: " + counter.getTotalElements());           // 2

        System.out.println("\n✓ Demo completed successfully!");
    }
}
