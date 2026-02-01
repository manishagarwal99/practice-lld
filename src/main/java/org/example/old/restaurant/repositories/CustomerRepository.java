package org.example.old.restaurant.repositories;

import org.example.old.restaurant.entity.Customer;
import org.example.old.restaurant.entity.Menu;
import org.example.old.restaurant.entity.Order;

public interface CustomerRepository extends UserRepository {

    Menu getMenu();

    void reserveTable(Customer customer);

    void reserveTable(Customer customer, int tableNumber);

    void placeOrder(Order order);
}
