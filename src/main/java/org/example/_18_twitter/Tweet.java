package org.example._18_twitter;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

class Tweet {
    final UUID id;
    final int userId;
    final String content;
    final long timestamp;
    // AtomicIntegers for thread-safe counters without global locking
    final AtomicInteger likes = new AtomicInteger(0);
    final AtomicInteger dislikes = new AtomicInteger(0);

    public Tweet(int userId, String content) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.content = ""; // Or a sequence generator
        this.timestamp = System.nanoTime(); // Higher precision for tie-breaking
    }
}
