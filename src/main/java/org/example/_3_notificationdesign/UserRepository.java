package org.example._3_notificationdesign;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {
    private static final Map<Integer, User> users = new HashMap<>();

    public static void addUser(User user) {
        users.put(user.getId(), user);
    }

    public static User getUserById(int id) {
        return users.get(id);
    }
}
