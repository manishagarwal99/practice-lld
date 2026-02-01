package org.example.old.restaurant.repositories;

import org.example.old.restaurant.entity.Admin;
import org.example.old.restaurant.entity.Category;
import org.example.old.restaurant.entity.MenuItem;
import org.example.old.restaurant.entity.Restaurant;
import org.example.old.restaurant.entity.Table;
import org.example.old.restaurant.entity.User;
import org.example.old.restaurant.exceptions.AdminNotFoundException;
import org.example.old.restaurant.exceptions.ErrorCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminRepoInMemImpl implements AdminRepository {
    private Restaurant restaurant;
    private final Map<String, Admin> admins = new HashMap<>();
    private static AdminRepoInMemImpl instance;

    public static AdminRepoInMemImpl getInstance(Restaurant restaurant){
        if(instance == null){
            return new AdminRepoInMemImpl(restaurant);
        }
        return instance;
    }

    private AdminRepoInMemImpl(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Override
    public User getUserByName(String name) {
        if (!admins.containsKey(name)) {
            throw new AdminNotFoundException(ErrorCode.NOTFOUND, "");
        }
        return admins.get(name);
    }

    @Override
    public void addUser(String name) {
        Admin admin = new Admin(restaurant, name);
        admins.put(admin.getName(), admin);
    }

    @Override
    public void updateUser(User user) {

    }

    @Override
    public void deleteUser(String name) {

    }

    @Override
    public void defineNoOfTables(int noOfTables) {
        restaurant.setNoOfTables(noOfTables);
        List<Table> freeTables = restaurant.getFreeTables();
        Map<Long, Table> tables = new HashMap<>();
        for(long i = 1; i <= noOfTables; i++) {
            tables.put(i, new Table(i));
        }
        freeTables.addAll(tables.values());
        restaurant.setTables(tables);
    }


    public void addItemToMenu(String name, boolean vegetarian, Category category, long price){
        addItemToMenu(new MenuItem(name, vegetarian, category, price));
    }
    @Override
    public void addItemToMenu(MenuItem menuItem) {
        restaurant.getMenu().addMenuItem(menuItem);
        System.out.println(restaurant.getMenu());
    }

    @Override
    public void deleteItemFromMenu(String name) {
        restaurant.getMenu().removeItem(name);
    }

    @Override
    public void updateItemInMenu(MenuItem menuItem) {
        restaurant.getMenu().updateMenuItem(menuItem);
    }

}
