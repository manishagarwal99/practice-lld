package org.example._18_twitter;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

class UserRepository {
    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    private final Map<UUID, Tweet> tweetMap = new ConcurrentHashMap<>();

    // UserID -> List of tweets POSTED by that user
    private final Map<Integer, List<Tweet>> userPersonalTimelines = new ConcurrentHashMap<>();

    // UserID -> Pre-computed feed (Push Model results)
    private final Map<Integer, TreeMap<Long, Tweet>> userFeed = new ConcurrentHashMap<>();

    public void saveTweet(Tweet tweet) {
        tweetMap.put(tweet.id, tweet);
        userPersonalTimelines.computeIfAbsent(tweet.userId, k -> new CopyOnWriteArrayList<>()).add(0, tweet);
    }

    public void addTweetToUserFeed(Integer userId, Tweet tweet) {
        userFeed.compute(userId, (id, timeline) -> {
            if (timeline == null) {
                timeline = new TreeMap<>(Comparator.reverseOrder());
            }
            timeline.put(tweet.timestamp, tweet);
            // Cap inbox size to save memory
            if (timeline.size() > 500) timeline.pollLastEntry();
            return timeline;
        });
    }

    public List<Tweet> getUserFeed(Integer userId, Long cursor, int limit) {
        TreeMap<Long, Tweet> timeline = userFeed.get(userId);
        if (timeline == null) return Collections.emptyList();

        SortedMap<Long, Tweet> subset = (cursor == null) ? timeline : timeline.tailMap(cursor, false);
        return subset.values().stream().limit(limit).toList();
    }

    public List<Tweet> getPersonalTimeline(Integer userId, Long cursor, int limit) {
        List<Tweet> tweets = userPersonalTimelines.getOrDefault(userId, Collections.emptyList());
        return tweets.stream()
            .filter(t -> cursor == null || t.timestamp < cursor)
            .limit(limit)
            .toList();
    }

    public User getUser(int id) {
        return users.get(id);
    }

    public void removeTweetsFromUserFeed(int userId, int followeeId) {
        TreeMap<Long, Tweet> timeline = userFeed.get(userId);
        if (timeline == null) return;

        // Use removeIf on the entry set to filter out tweets by the unfollowed user
        timeline.entrySet().removeIf(entry -> entry.getValue().userId == followeeId);
    }

    public List<Tweet> getTopLikedTweetsForUser(int userId, int k) {
        List<Tweet> allUserTweets = userPersonalTimelines.getOrDefault(userId, Collections.emptyList());

        // Max-heap approach using a stream for brevity
        // (or PriorityQueue for better large-scale performance)
        return allUserTweets.stream()
            .sorted((a, b) -> {
                int likeCompare = Integer.compare(b.likes.get(), a.likes.get());
                if (likeCompare != 0) return likeCompare;
                return Long.compare(b.timestamp, a.timestamp); // Recency tie-breaker
            })
            .limit(k)
            .toList();
    }
}
