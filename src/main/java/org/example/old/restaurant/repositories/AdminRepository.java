package org.example.old.restaurant.repositories;


import org.example.old.restaurant.entity.MenuItem;

public interface AdminRepository extends UserRepository {
    void defineNoOfTables(int noOfTables);
    void addItemToMenu(MenuItem menuItem);
    void deleteItemFromMenu(String name);
    void updateItemInMenu(MenuItem menuItem);

}

