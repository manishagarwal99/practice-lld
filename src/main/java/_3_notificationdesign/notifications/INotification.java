package _3_notificationdesign.notifications;

import _3_notificationdesign.User;

public interface INotification {
    String format(User user);
}