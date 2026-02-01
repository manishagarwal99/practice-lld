package org.example._3_notificationdesign;

import org.example._3_notificationdesign.channel.ChannelType;
import org.example._3_notificationdesign.notifications.NotificationEventType;

import java.util.List;

public record UserPreference(NotificationEventType type, List<ChannelType> channels) {
}
