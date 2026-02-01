package org.example.old.restaurant.entity;


import java.util.HashMap;
import java.util.Map;

public class Order {
    Long id;

    public Order(Customer customer) {
        this.customer = customer;
    }

    Customer customer;
    Map<MenuItem, Long> itemVsQuantity = new HashMap<>();
    public void addItem(MenuItem item, Long quantity){
        itemVsQuantity.put(item, quantity);
    }

    public Bill getBill(Customer customer, PaymentType paymentType) {
        customer.getTable().map(table -> {
            table.setBooked(false);
            return null;
        });
        return new Bill(this, paymentType);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Map<MenuItem, Long> getItemVsQuantity() {
        return itemVsQuantity;
    }

    public void setItemVsQuantity(Map<MenuItem, Long> itemVsQuantity) {
        this.itemVsQuantity = itemVsQuantity;
    }
}

