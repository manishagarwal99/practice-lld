package org.example._18_twitter;

import java.util.List;
import java.util.Set;

interface FeedUpdateStrategy {
    void onPostTweet(Tweet tweet, Set<Integer> followers, UserRepository repo);
    void contributeToFeed(int userId, Long cursor, int limit, List<Tweet> tweets, UserRepository repo);
}

class PushStrategy implements FeedUpdateStrategy {
    @Override
    public void onPostTweet(Tweet tweet, Set<Integer> followers, UserRepository repo) {
        for (Integer followerId : followers) {
            repo.addTweetToUserFeed(followerId, tweet);
        }
    }

    @Override
    public void contributeToFeed(int followeeId, Long cursor, int limit, List<Tweet> feedBuffer, UserRepository repo) {
        // No-op: Tweets were already pushed to the inbox
    }
}

class PullStrategy implements FeedUpdateStrategy {
    @Override
    public void onPostTweet(Tweet tweet, Set<Integer> followers, UserRepository repo) {
        // No-op: We don't fan out for celebrities
    }

    @Override
    public void contributeToFeed(int followeeId, Long cursor, int limit, List<Tweet> feedBuffer, UserRepository repo) {
        // Pull from the celebrity's personal timeline and add to the buffer
        List<Tweet> celebrityTweets = repo.getPersonalTimeline(followeeId, cursor, limit);
        feedBuffer.addAll(celebrityTweets);
    }
}

public class FeedStrategyFactory {
    private static final int CELEBRITY_THRESHOLD = 10000;
    private static final FeedUpdateStrategy PUSH = new PushStrategy();
    private static final FeedUpdateStrategy PULL = new PullStrategy();

    public static FeedUpdateStrategy getStrategy(User author) {
        if (author.followers.size() > CELEBRITY_THRESHOLD) {
            return PULL;
        }
        return PUSH;
    }
}
