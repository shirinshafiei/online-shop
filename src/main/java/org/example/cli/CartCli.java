package org.example.cli;

import org.example.service.CartService;

public class CartCli {

    private final CartService cartService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public CartCli(CartService cartService, ConsoleIO io, ConsoleFormatter formatter) {
        this.cartService = cartService;
        this.io = io;
        this.formatter = formatter;
    }

    public void showCart() {
        io.println(formatter.formatCart(cartService.getMyCart()));
    }

    public void addToCart() {
        long productId = io.readLong("Product id: ");
        int quantity = io.readInt("Quantity: ");
        cartService.addToCart(productId, quantity);
        io.println("The product was added to your cart.");
        showCart();
    }

    public void changeQuantity() {
        long productId = io.readLong("Product id: ");
        int quantity = io.readInt("New quantity: ");
        cartService.updateQuantity(productId, quantity);
        io.println("The quantity was changed.");
        showCart();
    }

    public void removeFromCart() {
        long productId = io.readLong("Product id to remove: ");
        cartService.removeFromCart(productId);
        io.println("The product was removed from your cart.");
        showCart();
    }

    public void clearCart() {
        if (io.readYesNo("Remove all products from your cart?")) {
            cartService.clearMyCart();
            io.println("Your cart is empty now.");
        }
    }
}
