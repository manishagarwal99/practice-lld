package org.example.old.restaurant.repositories;

import org.example.old.restaurant.entity.User;

public interface UserRepository {
    User getUserByName(String name);
    void addUser(String name);
    void updateUser(User user);
    void deleteUser(String name);
}

