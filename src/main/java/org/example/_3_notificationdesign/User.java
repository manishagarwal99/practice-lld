package org.example._3_notificationdesign;

import org.example._3_notificationdesign.channel.ChannelType;
import org.example._3_notificationdesign.notifications.NotificationEventType;

import java.util.Collections;
import java.util.List;

public class User {
    private final int id;
    private final String name;
    private final List<UserPreference> preferences;

    public User(int id, String name, List<UserPreference> preferences) {
        this.id = id;
        this.name = name;
        this.preferences = preferences;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    public List<ChannelType> getChannelsFor(NotificationEventType type) {
        return preferences.stream()
            .filter(pref -> pref.type() == type)
            .findFirst()
            .map(UserPreference::channels)
            .orElse(Collections.emptyList());
    }
}
