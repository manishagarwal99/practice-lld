package org.example.old.restaurant.entity;


import org.example.old.restaurant.repositories.CustomerRepository;

import java.util.Optional;

public class Customer extends User {
    public CustomerRepository customerRepository;
    public Table table;
    public Optional<Table> getTable(){
        return Optional.ofNullable(table);
    }
    public Customer(Restaurant restaurant, String name) {
        super(name);
        this.customerRepository = (CustomerRepository) Role.CUSTOMER.getRepository(restaurant);
    }

    public void setTable(Table table) {
        this.table = table;
    }
}
