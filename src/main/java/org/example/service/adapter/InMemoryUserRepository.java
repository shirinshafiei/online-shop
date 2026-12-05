package org.example.service.adapter;


import org.example.model.User;
import org.example.service.port.UserRepository;

/** In-memory storage of User objects. */
public class InMemoryUserRepository extends InMemoryRepository<User> implements UserRepository {

    public InMemoryUserRepository() {
        super(User::getId);
    }
}
