package org.example._15_leaderboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**Phase 1: The Naive Approach (Functionality First)
 * Goal: Just make it work.
 * Data Structure: HashMap<UserId, Score>
 *     Bottleneck: getTopK is O(Nlog N). You have to sort everyone just to get the top 5.
 *     Verdict: Good for 100 users, bad for 1 million.
 */
 public class Way1 {
    public static void main(String[] args) {
        NaiveLeaderboard lb = new NaiveLeaderboard();

        lb.addScore(1, 10);
        lb.addScore(2, 50);
        lb.addScore(3, 30);
        lb.addScore(1, 10); // User 1 is now 20

        System.out.println(lb.getTopK(2));
        // Output: [2=50, 3=30]
    }

    static class NaiveLeaderboard {
        // Map stores <UserId, Score>
        // We use a Map because looking up a user's current score is O(1)
        private Map<Integer, Integer> userScores = new HashMap<>();

        // 1. Update Score
        public void addScore(int userId, int score) {
            // If user doesn't exist, start at 0, then add score
            userScores.put(userId, userScores.getOrDefault(userId, 0) + score);
        }

        // 2. Get Top K
        public List<Map.Entry<Integer, Integer>> getTopK(int k) {
            // Step A: Convert the Map to a List of entries
            List<Map.Entry<Integer, Integer>> allUsers = new ArrayList<>(userScores.entrySet());

            // Step B: Sort the WHOLE list (The Bottleneck)
            // Sort descending by value (score)
            allUsers.sort((a, b) -> b.getValue() - a.getValue());

            // Step C: Return the top k
            if (k > allUsers.size()) {
                return allUsers;
            }
            return allUsers.subList(0, k);
        }
    }
}
