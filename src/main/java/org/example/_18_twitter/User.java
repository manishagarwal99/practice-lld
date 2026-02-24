package org.example._18_twitter;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class User {
    final int id;
    String name;
    // Using Set for O(1) follow/unfollow and to prevent duplicates
    final Set<Integer> following = ConcurrentHashMap.newKeySet();
    final Set<Integer> followers = ConcurrentHashMap.newKeySet();
    // Stores IDs of tweets posted by THIS user
    final List<Integer> myTweets = new CopyOnWriteArrayList<>();

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }
}