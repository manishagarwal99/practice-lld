package old.restaurant.entity;


import old.restaurant.repositories.AdminRepository;

public class Admin extends User {
    public AdminRepository repository;
    public Admin(Restaurant restaurant, String name) {
        super(name);
        this.repository = (AdminRepository) Role.ADMIN.getRepository(restaurant);
    }
}
