package org.example.service.adapter;

import org.example.model.Cart;
import org.example.service.port.CartRepository;

import java.util.Optional;

/** In-memory storage of Cart objects. */
public class InMemoryCartRepository extends InMemoryRepository<Cart> implements CartRepository {

    public InMemoryCartRepository() {
        super(Cart::getId);
    }

    @Override
    public Optional<Cart> findByUserId(Long userId) {
        return findAll().stream()
                .filter(cart -> cart.getUser().getId().equals(userId))
                .findFirst();
    }
}
