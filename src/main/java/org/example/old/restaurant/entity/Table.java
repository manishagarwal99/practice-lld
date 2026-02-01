package org.example.old.restaurant.entity;


import java.util.Optional;

public class Table{
    public Table(long id) {
        this.id =id;
    }
    private Long id;
    private boolean booked;
    private Customer customer;

    public void setBooked(boolean booked, Customer customer){
        this.booked = booked;
        this.customer = customer;
    }
    public Optional<Customer> getCustomer(){
        return Optional.ofNullable(customer);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
