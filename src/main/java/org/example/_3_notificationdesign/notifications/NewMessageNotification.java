package org.example._3_notificationdesign.notifications;

import org.example._3_notificationdesign.User;

public class NewMessageNotification  implements INotification{
    private final String message;
    public NewMessageNotification(String message) { this.message = message; }

    @Override
    public String format(User user) {
        return "Hey " + user.getName() + ", new message: " + message;
    }
}
