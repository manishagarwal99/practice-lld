package org.example.old.restaurant.entity;


public enum PaymentType {
    CREDITCARD(0),
    DEBITCARD(0),
    CASH(0);
    private int taxPercent;

    PaymentType(int taxPercent) {
        this.taxPercent = taxPercent;
    }

    public int getTaxPercent() {
        return taxPercent;
    }
}
