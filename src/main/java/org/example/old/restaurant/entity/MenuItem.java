package org.example.old.restaurant.entity;

public class MenuItem {
    public MenuItem(String name, boolean vegetarian, Category category, Long price) {
        this.name = name;
        this.vegetarian = vegetarian;
        this.category = category;
        this.price = price;
    }

    private String name;
    private boolean vegetarian;
    private Category category;
    private Long price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }
}
