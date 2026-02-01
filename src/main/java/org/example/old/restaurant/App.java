package org.example.old.restaurant;

import org.example.old.restaurant.entity.Admin;
import org.example.old.restaurant.entity.Category;
import org.example.old.restaurant.entity.Customer;
import org.example.old.restaurant.entity.MenuItem;
import org.example.old.restaurant.entity.Order;
import org.example.old.restaurant.entity.PaymentType;
import org.example.old.restaurant.entity.Restaurant;
import org.example.old.restaurant.repositories.CustomerRepository;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        Restaurant restaurant = new Restaurant();
        Admin admin = new Admin(restaurant, "admin");
        restaurant.addAdmin(admin);

        admin.repository.addItemToMenu(new MenuItem("test", true, Category.MAIN_COURSE,100L));

        Customer aravindh = new Customer(restaurant, "Aravindh");
        CustomerRepository customerRepository = aravindh.customerRepository;
        restaurant.addCustomer(aravindh);

        Order order = new Order(aravindh);
        long count = 1;
        for (MenuItem vegOption : restaurant.getMenu().getVegOptions()) {
            order.addItem(vegOption, count++);
        }
        customerRepository.reserveTable(aravindh);
        customerRepository.placeOrder(order);
        order.getBill(aravindh, PaymentType.CREDITCARD);

    }
}
