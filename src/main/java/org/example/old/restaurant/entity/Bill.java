package org.example.old.restaurant.entity;

import java.util.Map;

public class Bill {
    Order order;
    PaymentType paymentType;
    long bill;

    public Bill(Order order, PaymentType paymentType) {
        this.order = order;
        this.paymentType = paymentType;
        this.bill = getBill();
    }

    public long getBill(){
        long bill = 0;
        for (Map.Entry<MenuItem, Long> menuItemLongEntry : order.itemVsQuantity.entrySet()) {
            MenuItem menuItem = menuItemLongEntry.getKey();
            Long quantity = menuItemLongEntry.getValue();
            bill += quantity * menuItem.getPrice();
            bill += (paymentType.getTaxPercent()/100 * bill);
        }
        return bill;
    }

}
