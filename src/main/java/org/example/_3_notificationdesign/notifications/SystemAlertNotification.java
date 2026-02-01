package org.example._3_notificationdesign.notifications;

import org.example._3_notificationdesign.User;

public class SystemAlertNotification  implements INotification{
    private final String alert;
    public SystemAlertNotification(String alert) { this.alert = alert; }

    @Override
    public String format(User user) {
        return "System Alert: " + alert;
    }
}
