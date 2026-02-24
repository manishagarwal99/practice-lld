package _3_notificationdesign;

import _3_notificationdesign.channel.ChannelType;
import _3_notificationdesign.notifications.NotificationEventType;

import java.util.List;

public record UserPreference(NotificationEventType type, List<ChannelType> channels) {
}
