package org.example._15_leaderboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class Way3 {
    class User {
        int id;
        int score;

        public User(int id, int score) {
            this.id = id;
            this.score = score;
        }
    }

    /**
     * The Goal: Fix the slow read speed O(N log N) from Phase 2.
     * The Strategy: Instead of sorting everyone when requested, we keep the users pre-sorted at all times using a TreeSet.
     * The Trade-off: We must introduce a Global Lock (synchronized) to prevent the TreeSet from becoming corrupt when multiple threads update it.
     */
    class SynchronizedLeaderboard {
        // 1. Map for fast O(1) lookup by ID
        private final Map<Integer, User> userMap = new HashMap<>();

        // 2. TreeSet keeps users sorted by Score Descending, then ID
        private final TreeSet<User> sortedUsers = new TreeSet<>((a, b) -> {
            if (a.score != b.score) return b.score - a.score;
            return a.id - b.id;
        });

        // --- WRITE PATH (Slower, Blocking) ---
        // Complexity: O(log N) due to TreeSet insertion
        // "synchronized" acts as a GLOBAL LOCK. Only 1 thread can update at a time.
        public synchronized void addScore(int userId, int score) {
            User user = userMap.get(userId);

            if (user != null) {
                // CRITICAL STEP:
                // We must remove the user BEFORE updating the score.
                // If we update the score while they are in the Set, the Set loses track of them.
                sortedUsers.remove(user);
                user.score += score;
                sortedUsers.add(user);
            } else {
                // New User
                user = new User(userId, score);
                userMap.put(userId, user);
                sortedUsers.add(user);
            }
        }

        // --- READ PATH (Blazing Fast) ---
        // Complexity: O(K) - Just picking the first K elements
        // Must be synchronized so we don't read while someone is removing a user
        public synchronized List<User> getTopK(int k) {
            // limit(k) on a stream is very efficient for TreeSets
            return sortedUsers.stream().limit(k).toList();
        }

    }
}
