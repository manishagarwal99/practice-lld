package old.restaurant;

import old.restaurant.entity.Admin;
import old.restaurant.entity.Category;
import old.restaurant.entity.Customer;
import old.restaurant.entity.MenuItem;
import old.restaurant.entity.Order;
import old.restaurant.entity.PaymentType;
import old.restaurant.entity.Restaurant;
import old.restaurant.repositories.CustomerRepository;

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
