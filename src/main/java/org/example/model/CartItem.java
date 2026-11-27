package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

public class CartItem {

    private final Product product;
    private int quantity;
    private final Cart cart;

    public CartItem(Product product, int quantity, Cart cart) {
        this.product = Objects.requireNonNull(product, "product");
        this.cart = Objects.requireNonNull(cart, "cart");
        Guard.requirePositive(quantity, "Quantity");
        this.quantity = quantity;
    }

    public void increaseQuantity(int amount) {
        Guard.requirePositive(amount, "Quantity");
        this.quantity += amount;
    }

    public void updateQuantity(int quantity) {
        Guard.requirePositive(quantity, "Quantity");
        this.quantity = quantity;
    }

    public BigDecimal calculateSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Cart getCart() {
        return cart;
    }
}
