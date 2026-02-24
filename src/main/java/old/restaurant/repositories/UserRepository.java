package old.restaurant.repositories;

import old.restaurant.entity.User;

public interface UserRepository {
    User getUserByName(String name);
    void addUser(String name);
    void updateUser(User user);
    void deleteUser(String name);
}

