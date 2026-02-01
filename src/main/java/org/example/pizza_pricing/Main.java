package org.example.pizza_pricing;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        PizzaPricing p = new PizzaPricing(200, 10, "small");
        p.addTopping("cheeseburst", 1);  // true, tax uplift +30%
        p.addTopping("onion", 2);        // true
        int price = p.getFinalPrice();   // 407
        System.out.println(price);
    }
}

class PizzaPricing {
    private Pizza pizza;
    private boolean hasCheeseBurst = false;
    private boolean hasMushroom = false;
    private boolean cheeseBurstUpliftApplied = false;

    public PizzaPricing(int basePrice, int taxPercentage, String size) {
        this.pizza = new BasePizza(basePrice, taxPercentage, size);
    }

    public boolean addTopping(String topping, int servings) {
        if (servings <= 0) return false;
        topping = topping.toLowerCase();

        // Mutual exclusion rule
        if (topping.equals("cheeseburst") && hasMushroom) return false;
        if (topping.equals("mushroom") && hasCheeseBurst) return false;

        // Cheeseburst special
        if (topping.equals("cheeseburst")) {
            pizza = new CheeseBurstDecorator(pizza, servings, cheeseBurstUpliftApplied);
            hasCheeseBurst = true;
            cheeseBurstUpliftApplied = true;
            return true;
        }

        // Normal topping
        if (GenericToppingDecorator.COST_MAP.containsKey(topping)) {
            pizza = new GenericToppingDecorator(pizza, topping, servings);
            if (topping.equals("mushroom")) hasMushroom = true;
            return true;
        }

        return false; // unknown topping
    }

    public int getFinalPrice() {
        double finalPrice = pizza.getFinalPrice();
        return (int) (finalPrice + 0.5); // Round half up
    }
}

class GenericToppingDecorator extends ToppingDecorator {
    static final Map<String, Integer> COST_MAP = Map.of(
        "corn", 50,
        "onion", 30,
        "capsicum", 50,
        "pineapple", 60,
        "mushroom", 40
    );

    public GenericToppingDecorator(Pizza pizza, String toppingName, int servings) {
        super(pizza, toppingName, servings);
    }

    @Override
    public double getToppingsCost() {
        double prevCost = basePizza.getToppingsCost();
        Integer costPerServing = COST_MAP.getOrDefault(toppingName, 0);
        return prevCost + costPerServing * servings;
    }
}

class CheeseBurstDecorator extends ToppingDecorator {
    private static final int FIRST_SERVING_COST = 100;
    private static final int ADDITIONAL_SERVING_COST = 70;

    private boolean upliftApplied = false;

    public CheeseBurstDecorator(Pizza pizza, int servings, boolean upliftAlreadyApplied) {
        super(pizza, "cheeseburst", servings);
        this.upliftApplied = upliftAlreadyApplied;
    }

    @Override
    public double getToppingsCost() {
        double prevCost = basePizza.getToppingsCost();
        if (servings <= 0) return prevCost;
        double cost = FIRST_SERVING_COST + (servings - 1) * ADDITIONAL_SERVING_COST;
        return prevCost + cost;
    }

    @Override
    public double getTaxRate() {
        double current = basePizza.getTaxRate();
        if (!upliftApplied) {
            return current + 0.30 * current;  // +30% uplift
        }
        return current;
    }
}
abstract class ToppingDecorator implements Pizza {
    protected Pizza basePizza;
    protected String toppingName;
    protected int servings;

    public ToppingDecorator(Pizza pizza, String toppingName, int servings) {
        this.basePizza = pizza;
        this.toppingName = toppingName;
        this.servings = servings;
    }

    public double getBasePrice() { return basePizza.getBasePrice(); }
    public double getTaxRate() { return basePizza.getTaxRate(); }
    public double getToppingsCost() { return basePizza.getToppingsCost(); }
    public double getSubTotal() { return getBasePrice() + getToppingsCost(); }

    public double getFinalPrice() {
        double subtotal = getSubTotal();
        double taxAmt = subtotal * (getTaxRate() / 100.0);
        return subtotal + taxAmt;
    }
}
class BasePizza implements Pizza {
    protected double basePrice;
    protected double taxPercentage;
    protected String size;

    public BasePizza(int basePrice, int taxPercentage, String size) {
        this.basePrice = basePrice;
        this.taxPercentage = taxPercentage;
        this.size = size;
    }

    public double getBasePrice() { return basePrice; }
    public double getTaxRate() { return taxPercentage; }
    public double getToppingsCost() { return 0; }
    public double getSubTotal() { return basePrice; }

    public double getFinalPrice() {
        double subtotal = getSubTotal();
        double taxAmt = subtotal * (getTaxRate() / 100.0);
        return subtotal + taxAmt;
    }
}

interface Pizza {
    double getBasePrice();
    double getTaxRate();
    double getToppingsCost();
    double getSubTotal();
    double getFinalPrice();
}

