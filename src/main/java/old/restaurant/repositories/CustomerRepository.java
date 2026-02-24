package old.restaurant.repositories;

import old.restaurant.entity.Customer;
import old.restaurant.entity.Menu;
import old.restaurant.entity.Order;

public interface CustomerRepository extends UserRepository {

    Menu getMenu();

    void reserveTable(Customer customer);

    void reserveTable(Customer customer, int tableNumber);

    void placeOrder(Order order);
}
