package _3_notificationdesign.channel;

import _3_notificationdesign.notifications.INotification;
import _3_notificationdesign.User;

public interface IChannel {
    void deliver(User user, INotification notification);
}
