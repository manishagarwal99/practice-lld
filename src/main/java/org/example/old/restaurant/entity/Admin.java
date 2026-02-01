package org.example.old.restaurant.entity;


import org.example.old.restaurant.repositories.AdminRepository;

public class Admin extends User {
    public AdminRepository repository;
    public Admin(Restaurant restaurant, String name) {
        super(name);
        this.repository = (AdminRepository) Role.ADMIN.getRepository(restaurant);
    }
}
