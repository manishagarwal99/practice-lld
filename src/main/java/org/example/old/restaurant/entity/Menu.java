package org.example.old.restaurant.entity;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Menu {
    private Map<String, MenuItem> menuItems = new HashMap<>();

    public List<MenuItem> getMenuItems(){
        return menuItems.values().stream().toList();
    }

    private List<MenuItem> getFilteredOptions(Predicate<MenuItem> predicate) {
        return getMenuItems().stream().filter(predicate).collect(Collectors.toList());
    }

    public List<MenuItem> getVegOptions(){
        return getFilteredOptions(MenuItem::isVegetarian);
    }

    private List<MenuItem> getItemsOfCategory(Category category){
        return getFilteredOptions(m -> m.getCategory().equals(category));
    }
    public List<MenuItem> getStarters() {
        return getItemsOfCategory(Category.STARTER);
    }

    public List<MenuItem> getMainCourse() {
        return getItemsOfCategory(Category.MAIN_COURSE);
    }

    public List<MenuItem> getDesserts() {
        return getItemsOfCategory(Category.DESSERT);
    }

    public void addMenuItem(MenuItem menuItem) {
        menuItems.put(menuItem.getName(), menuItem);
    }

    public void removeItem(String name) {
        menuItems.remove(name);
    }

    public void updateMenuItem(MenuItem menuItem) {
        addMenuItem(menuItem);
    }

    @Override
    public String toString() {
        return "Menu{" +
                "menuItems=" + menuItems.toString() +
                '}';
    }
}
