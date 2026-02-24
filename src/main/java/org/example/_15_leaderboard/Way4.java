package org.example._15_leaderboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class Way4 {

    static class User {
        int id;
        int score;

        public User(int id, int score) {
            this.id = id;
            this.score = score;
        }

        @Override
        public String toString() {
            return "User{id=" + id + ", score=" + score + "}";
        }

        // Essential for HashMap/HashSet correctness
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            User user = (User) o;
            return id == user.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }


    /**
     * The Goal: Fix the "Global Lock" bottleneck from Phase 3 so multiple users can update scores at the same time.
     * The Strategy: Striped Locking. Instead of 1 lock for the whole leaderboard, we use 64 locks. The Logic:
     * <p>
     * User 1 maps to Lock 1
     * User 2 maps to Lock 2.
     * They can now update in parallel.
     * User 65 maps to Lock 1 (Collision). They wait for User 1.
     *
     * The Win: Massive Write Throughput. In a system with 8 CPU cores, you can theoretically handle 8 simultaneous updates (as long as they don't hit the same stripe).
     *
     * The Fail: Reads are Expensive. Every time you call getTopK, you freeze the entire system.
     *
     * If you have 10,000 readers per second, your writers will starve (because the locks are always held by readers).
     * */
    static class LeaderBoardService {
        // WRITE Layer (The Truth)
        private final Map<Integer, User> userMap = new HashMap<>();
        // Sorted by Score Descending, then ID Ascending
        private final TreeSet<User> sortedUsers = new TreeSet<>((a, b) -> {
            if (a.score != b.score) return b.score - a.score;
            return a.id - b.id;
        });

        // READ Layer (The Cache)
        private volatile List<User> cachedTopK = new ArrayList<>();

        // LOCKS (Striped)
        private final int STRIPE_COUNT = 16; // Reduced to 16 for this demo
        private final Lock[] locks = new ReentrantLock[STRIPE_COUNT];

        public LeaderBoardService() {
            for (int i = 0; i < STRIPE_COUNT; i++) {
                locks[i] = new ReentrantLock();
            }
        }

        private Lock getLock(int userId) {
            return locks[Math.abs(userId % STRIPE_COUNT)];
        }

        // --- WRITE PATH ---
        public void updateScore(int userId, int points) {
            Lock lock = getLock(userId);
            lock.lock();
            try {
                User user = userMap.getOrDefault(userId, new User(userId, 0));

                // Critical Section: Remove -> Update -> Add
                sortedUsers.remove(user);
                user.score += points;
                userMap.put(userId, user);
                sortedUsers.add(user);

                // System.out.println("Updated User " + userId + " to score " + user.score);
            } finally {
                lock.unlock();
            }
        }

        // --- READ PATH ---
        // Returns the cached list instantly (non-blocking)
        public List<User> getTopK(int k) {
            List<User> currentCache = cachedTopK;
            if (k > currentCache.size()) {
                return currentCache;
            }
            return currentCache.subList(0, k);
        }

        // --- CACHE REFRESHER ---
        // The "Stop The World" Snapshot
        public void refreshCache(int k) {
            // 1. Lock All Stripes (in order to prevent deadlock)
            for (int i = 0; i < STRIPE_COUNT; i++) {
                locks[i].lock();
            }

            try {
                // 2. Take Snapshot
                List<User> snapshot = sortedUsers.stream()
                    .limit(k)
                    .collect(Collectors.toList());

                // 3. Update Reference
                this.cachedTopK = snapshot;
                // System.out.println("--- Cache Refreshed ---");

            } finally {
                // 4. Unlock All
                for (int i = 0; i < STRIPE_COUNT; i++) {
                    locks[i].unlock();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LeaderBoardService service = new LeaderBoardService();
        int numberOfUsers = 50;
        int topK = 5;

        // Thread Pool to simulate concurrent traffic
        ExecutorService executor = Executors.newFixedThreadPool(10);

        // 1. Background Task: Refresh Cache every 100ms
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> service.refreshCache(topK), 0, 100, TimeUnit.MILLISECONDS);

        System.out.println("Starting simulation...");

        // 2. Simulation: 10,000 updates fired concurrently
        for (int i = 0; i < 10000; i++) {
            final int userId = (int) (Math.random() * numberOfUsers); // Random user 0-49
            executor.submit(() -> {
                service.updateScore(userId, 1);
            });

            // Every 2000 ops, print the leaderboard to show progress
            if (i % 2000 == 0) {
                Thread.sleep(50); // specific sleep to let cache refresh catch up for demo
                System.out.println("Current Top " + topK + ": " + service.getTopK(topK));
            }
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        // Final Refresh to ensure we see the end state
        service.refreshCache(topK);

        System.out.println("\nFinal Top " + topK + ": " + service.getTopK(topK));
        scheduler.shutdown();
    }

}
