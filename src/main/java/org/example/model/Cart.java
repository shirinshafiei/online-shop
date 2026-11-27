package org.example.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Cart {

    private final Long id;
    private final List<CartItem> items = new ArrayList<>();
    private final User user;

    public Cart(Long id, User user) {
        this.id = Objects.requireNonNull(id, "id");
        this.user = Objects.requireNonNull(user, "user");
    }

    public void addItem(Product product, int quantity) {
        Objects.requireNonNull(product, "product");
        Guard.requirePositive(quantity, "Quantity");
        Optional<CartItem> existing = findItem(product.getId());
        int newQuantity = quantity + existing.map(CartItem::getQuantity).orElse(0);
        if (!product.isAvailable(newQuantity)) {
            throw new IllegalStateException("The requested quantity is not available.");
        }
        if (existing.isPresent()) {
            existing.get().increaseQuantity(quantity);
        } else {
            items.add(new CartItem(product, quantity, this));
        }
    }

    public void removeItem(Long productId) {
        boolean removed = items.removeIf(item -> item.getProduct().getId().equals(productId));
        if (!removed) {
            throw new IllegalArgumentException("The product is not in the cart.");
        }
    }

    public void updateQuantity(Long productId, int quantity) {
        Guard.requirePositive(quantity, "Quantity");
        CartItem item = findItem(productId)
                .orElseThrow(() -> new IllegalArgumentException("The product is not in the cart."));
        if (!item.getProduct().isAvailable(quantity)) {
            throw new IllegalStateException("The requested quantity is not available.");
        }
        item.updateQuantity(quantity);
    }

    public void clear() {
        items.clear();
    }

    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.calculateSubtotal());
        }
        return total;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private Optional<CartItem> findItem(Long productId) {
        return items.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }

    public Long getId() {
        return id;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public User getUser() {
        return user;
    }
}
