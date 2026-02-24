package org.example._15_leaderboard;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicReference;

public class Way9 {

    public final class Player {
        private final String userId;
        private int score;

        public Player(String userId, int score) {
            this.userId = userId;
            this.score = score;
        }

        public String getUserId() {
            return userId;
        }

        public int getScore() {
            return score;
        }
    }

    /**
     * This approach is without caching the data. just separating the read and writes
     * The read will give near real time data
     */
    public class SnapshotLeaderboard {



        /**
         * TreeSet : is not concurrent. 1. It has One global lock 2. Reads block write 3. Writes block reads
         * Striped Locking: Can sometimes achieve higher raw write throughput if the contention is low,
         * because TreeSet insertions are very fast.
         *
         * ConcurrentSkipListSet : 1. Concurrent, sorted, navigable set 2. Backed by a Skip List 3. Designed for high concurrency
         *
         * A Skip List is like a Linked List, but with multiple layers of "express lanes" that allow you to skip
         * over large chunks of data.Searching: O(log N) (Same speed as a Tree).
         * Concurrency: Unlike a Tree, which needs rebalancing (changing many pointers at once), a Skip List only
         * updates local pointers.
         * This allows multiple threads to edit different parts of the list at the same time without stepping on each other's toes.
         * Excellent latency (reads are instant), but writes are slightly slower because of the CAS overhead.
         * */
        private final ConcurrentSkipListSet<Player> rankingSet =
            new ConcurrentSkipListSet<>(Comparator.comparingInt(Player::getScore)
                .reversed()
                .thenComparing(Player::getUserId));

        // Immutable snapshot for readers
        private final AtomicReference<List<Player>> snapshot =
            new AtomicReference<>(List.of());

        private final ConcurrentHashMap<String, Player> scoreMap =
            new ConcurrentHashMap<>();

        // Called VERY frequently
        public void updateScore(String userId, int score) {

            // We utilize compute() to ensure the update for a SINGLE user is atomic
            scoreMap.compute(userId, (key, existingUser) -> {
                if (existingUser == null) {
                    existingUser = new Player(userId, 0);
                } else {
                    // Critical: Remove from set BEFORE updating score
                    rankingSet.remove(existingUser);
                }

                existingUser.score += score;

                // Add back to set with new score
                rankingSet.add(existingUser);

                return existingUser;
            });
        }

        // Called periodically / async / scheduled
        public void refreshSnapshot(int topN) {
            List<Player> top =  rankingSet.stream().limit(topN).toList();
            snapshot.set(top); // immutable publish
        }

        // HOT READ PATH (no locks)
        public List<Player> getTopPlayers() {
            return snapshot.get();
        }
    }
}
