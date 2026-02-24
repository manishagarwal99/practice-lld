package org.example._18_twitter;

import java.util.ArrayList;
import java.util.List;

class TwitterService {
    private final UserRepository repo;
    private final int CELEBRITY_THRESHOLD = 10000;

    public TwitterService(UserRepository repo) {
        this.repo = repo;
    }

    public void postTweet(int userId, String content) {
        User author = repo.getUser(userId);
        Tweet tweet = new Tweet(userId, content);
        repo.saveTweet(tweet);

        // Determine Strategy
        FeedUpdateStrategy strategy = FeedStrategyFactory.getStrategy(author);

        strategy.onPostTweet(tweet, author.followers, repo);
    }

    public List<Tweet> generateNewsFeed(int userId, Long cursor, int limit) {
        User user = repo.getUser(userId);

        // 1. Get Push-based tweets (from regular users)
        List<Tweet> feed = new ArrayList<>(repo.getUserFeed(userId, cursor, limit));

        // 2. Pull-based: Get tweets from celebrities this user follows
        for (Integer followeeId : user.following) {
            User followee = repo.getUser(followeeId);
            FeedUpdateStrategy strategy = FeedStrategyFactory.getStrategy(followee);

            // Only PullStrategy will actually add anything here
            strategy.contributeToFeed(followeeId, cursor, limit, feed, repo);
        }

        // 3. Re-sort combined list and limit (Merge Sort logic)
        return feed.stream()
            .sorted((a, b) -> Long.compare(b.timestamp, a.timestamp))
            .limit(limit)
            .toList();
    }

    public void follow(int followerId, int followeeId) {
        User follower = repo.getUser(followerId);
        User followee = repo.getUser(followeeId);

        if (follower == null || followee == null) return;

        // 1. Update Relationships
        follower.following.add(followeeId);
        followee.followers.add(followerId);

        // 2. Simple Backfill
        // Even for celebrities, it's nice to pull their recent
        // tweets into the follower's feed once.
        List<Tweet> recentTweets = repo.getPersonalTimeline(followeeId, null, 50);
        for (Tweet t : recentTweets) {
            repo.addTweetToUserFeed(followerId, t);
        }
    }

    public void unfollow(int followerId, int followeeId) {
        User follower = repo.getUser(followerId);
        User followee = repo.getUser(followeeId);

        if (follower != null && followee != null) {
            follower.following.remove(followeeId);
            followee.followers.remove(followerId);

            // Cleanup: remove followee's tweets from follower's view
            repo.removeTweetsFromUserFeed(followerId, followeeId);
        }
    }
}
