package old.restaurant.entity;


import old.restaurant.repositories.AdminRepoInMemImpl;
import old.restaurant.repositories.CustomerRepoInMemImpl;
import old.restaurant.repositories.UserRepository;

public enum Role {
    ADMIN {
        @Override
        public UserRepository getRepository(Restaurant restaurant) {
            return AdminRepoInMemImpl.getInstance(restaurant) ;
        }
    },
    STAFF {
        @Override
        public UserRepository getRepository(Restaurant restaurant) {
            return null;
        }
    },
    CUSTOMER {
        @Override
        public UserRepository getRepository(Restaurant restaurant) {
            return CustomerRepoInMemImpl.getInstance(restaurant);
        }
    };

    public abstract UserRepository getRepository(Restaurant restaurant);
//    public abstract User getRoleBasedUser(String name);
}
