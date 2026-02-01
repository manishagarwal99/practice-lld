package org.example.old.restaurant.repositories;

import org.example.old.restaurant.entity.Customer;
import org.example.old.restaurant.entity.Menu;
import org.example.old.restaurant.entity.Order;
import org.example.old.restaurant.entity.Restaurant;
import org.example.old.restaurant.entity.Table;
import org.example.old.restaurant.entity.User;
import org.example.old.restaurant.exceptions.ErrorCode;
import org.example.old.restaurant.exceptions.NoTablesAvailableException;
import org.example.old.restaurant.exceptions.ReservationRequiredException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerRepoInMemImpl implements CustomerRepository {
    private final Map<String, Customer> customers = new HashMap<>();
    private final Restaurant restaurant;
    private static CustomerRepoInMemImpl instance;

    public static CustomerRepoInMemImpl getInstance(Restaurant restaurant){
        if(instance == null){
            return new CustomerRepoInMemImpl(restaurant);
        }
        return instance;
    }

    public CustomerRepoInMemImpl(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    @Override
    public Menu getMenu() {
        return restaurant.getMenu();
    }

    @Override
    public void reserveTable(Customer customer) {
        this.reserveTable(customer, -1);
    }

    @Override
    public void reserveTable(Customer customer, int tableNumber) {
        List<Table> freeTables = restaurant.getFreeTables();

        if(freeTables.isEmpty()){
            throw new NoTablesAvailableException(ErrorCode.NO_TABLES_AVAILABLE, "");
        }

        if (tableNumber > 0 && freeTables.stream().noneMatch(table -> table.getId()==tableNumber)) {
            throw new NoTablesAvailableException(ErrorCode.NO_TABLES_AVAILABLE, "Request table not available");
        }
        Table table = freeTables.get(0);
        table.setBooked(true, customer);
        freeTables.remove(freeTables.size() - 1);
        restaurant.getBookedTables().add(table);

        customer.setTable(table);
    }

    @Override
    public void placeOrder(Order order) {
        order.getCustomer().getTable().orElseThrow(() -> new ReservationRequiredException(ErrorCode.NO_RESERVATION));
        restaurant.placeOrder(order);
    }

    @Override
    public User getUserByName(String name) {
        return null;
    }

    @Override
    public void addUser(String name) {
        Customer customer = new Customer(restaurant, name);
        customers.put(customer.getName(), customer);

    }

    @Override
    public void updateUser(User user) {

    }

    @Override
    public void deleteUser(String name) {

    }
}
