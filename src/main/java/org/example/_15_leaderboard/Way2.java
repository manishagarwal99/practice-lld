package org.example._15_leaderboard;

import java.util.AbstractMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Phase 2: Thread-Safe Writes (The "Atomic" Fix)
 * Goal: Stop race conditions on updates (e.g., two threads adding points at the same time).
 * Solution: Replace Integer with AtomicInteger or use ConcurrentHashMap.
 * Bottleneck: getTopK is still slow O(N log N). We fixed the crash, but not the speed.
 * Verdict: Good for accuracy, still bad for performance.
 * */
public class Way2 {

    class AtomicLeaderboard {
        // 1. Thread-Safe Map
        // Key: UserId, Value: AtomicInteger (Thread-safe counter)
        private final ConcurrentHashMap<Integer, AtomicInteger> userScores = new ConcurrentHashMap<>();

        // --- WRITE PATH (Fast & Thread-Safe) ---
        // Complexity: O(1)
        public void addScore(int userId, int score) {
            // computeIfAbsent ensures we don't create duplicates if two threads enter at once.
            // addAndGet is an atomic hardware operation (CAS) - no heavy locks involved.
            userScores.computeIfAbsent(userId, k -> new AtomicInteger(0))
                .addAndGet(score);
        }

        // --- READ PATH (Correct but Slow) ---
        // Complexity: O(N log N) - We are still sorting EVERYONE
        public List<String> getTopK(int k) {
            return userScores.entrySet().stream()
                // STEP 1: SNAPSHOT
                // We MUST convert AtomicInteger to a regular int here.
                // If we try to sort "live" AtomicIntegers, and a value changes *during* the sort,
                // Java's TimSort can crash with "Comparison method violates its general contract".
                .map(entry -> new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue().get()))

                // STEP 2: SORT EVERYTHING (The Bottleneck)
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))

                // STEP 3: PICK TOP K
                .limit(k)
                .map(entry -> "User " + entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.toList());
        }
    }
}
