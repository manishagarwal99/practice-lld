package org.example.old.restaurant.entity;

import org.example.old.restaurant.repositories.AdminRepository;
import org.example.old.restaurant.repositories.CustomerRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Restaurant {
    AdminRepository adminRepository;
    CustomerRepository customerRepository;

    private Menu menu = new Menu();

    private Map<Long, Table> tables = new HashMap<>();
    private List<Table> bookedTables = new ArrayList<>();
    private List<Table> freeTables = new ArrayList<>();

    private Map<Long, Customer> customers = new HashMap<>();
    private Deque<Order> orderQueue = new ArrayDeque<>();
    private int noOfTables;

    public Restaurant() {
        this.adminRepository = (AdminRepository) Role.ADMIN.getRepository(this);
        this.customerRepository = (CustomerRepository) Role.CUSTOMER.getRepository(this);
        adminRepository.addUser("SysAdmin");
        adminRepository.defineNoOfTables(10);
    }

    public void placeOrder(Order order) {
        orderQueue.offer(order);
    }

    public void addAdmin(Admin admin) {
        adminRepository.addUser(admin.getName());
        System.out.println("new admin " + admin.getName());
    }

    public void addCustomer(Customer customer) {
        customerRepository.addUser(customer.getName());
        System.out.println("new Customer: " + customer.getName());
    }

    public Menu getMenu() {
        return menu;
    }

    public Map<Long, Table> getTables() {
        return tables;
    }

    public List<Table> getBookedTables() {
        return bookedTables;
    }

    public List<Table> getFreeTables() {
        return freeTables;
    }

    public AdminRepository getAdminRepository() {
        return adminRepository;
    }

    public void setAdminRepository(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public CustomerRepository getCustomerRepository() {
        return customerRepository;
    }

    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public void setTables(Map<Long, Table> tables) {
        this.tables = tables;
    }

    public void setBookedTables(List<Table> bookedTables) {
        this.bookedTables = bookedTables;
    }

    public void setFreeTables(List<Table> freeTables) {
        this.freeTables = freeTables;
    }

    public Map<Long, Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(Map<Long, Customer> customers) {
        this.customers = customers;
    }

    public Deque<Order> getOrderQueue() {
        return orderQueue;
    }

    public void setOrderQueue(Deque<Order> orderQueue) {
        this.orderQueue = orderQueue;
    }

    public int getNoOfTables() {
        return noOfTables;
    }

    public void setNoOfTables(int noOfTables) {
        this.noOfTables = noOfTables;
    }
}


