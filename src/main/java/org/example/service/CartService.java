package org.example.service;

import java.math.BigDecimal;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.CartCleaner;
import org.example.service.port.CartProvider;
import org.example.service.port.CartRepository;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductLookup;

/** Use cases about the shopping cart. Every method works on the cart of the logged-in user. */
public class CartService implements CartProvider, CartCleaner {

    private final CartRepository carts;
    private final ProductLookup products;
    private final CurrentUserProvider session;

    public CartService(CartRepository carts, ProductLookup products, CurrentUserProvider session) {
        this.carts = carts;
        this.products = products;
        this.session = session;
    }

    /** Returns the cart of the logged-in user (created on first use). */
    @Override
    public Cart getMyCart() {
        return cartOf(session.requireLogin());
    }

    public Cart addToCart(Long productId, int quantity) {
        User user = session.requireLogin();
        Validator.requirePositive(quantity, "Quantity");
        Product product = products.findById(productId);
        if (!product.isActive()) {
            throw new ValidationException("This product is not available for purchase.");
        }
        Cart cart = cartOf(user);
        int alreadyInCart = quantityInCart(cart, productId);
        if (!product.isAvailable(alreadyInCart + quantity)) {
            throw new ValidationException("Not enough stock. In stock: " + product.getStock()
                    + ", already in your cart: " + alreadyInCart + ".");
        }
        cart.addItem(product, quantity);
        carts.save(cart);
        return cart;
    }

    public Cart updateQuantity(Long productId, int quantity) {
        Cart cart = getMyCart();
        Validator.requirePositive(quantity, "Quantity");
        Product product = requireItem(cart, productId).getProduct();
        if (!product.isAvailable(quantity)) {
            throw new ValidationException("The requested quantity is not available. In stock: "
                    + product.getStock() + ".");
        }
        cart.updateQuantity(productId, quantity);
        carts.save(cart);
        return cart;
    }

    public Cart removeFromCart(Long productId) {
        Cart cart = getMyCart();
        requireItem(cart, productId);
        cart.removeItem(productId);
        carts.save(cart);
        return cart;
    }

    public Cart clearMyCart() {
        Cart cart = getMyCart();
        cart.clear();
        carts.save(cart);
        return cart;
    }

    public BigDecimal calculateMyCartTotal() {
        return getMyCart().calculateTotal();
    }

    /** Used by the payment flow (no login needed): empties the cart of the given user. */
    @Override
    public void clearCartOfUser(Long userId) {
        carts.findByUserId(userId).ifPresent(cart -> {
            cart.clear();
            carts.save(cart);
        });
    }

    private Cart cartOf(User user) {
        return carts.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart(carts.nextId(), user);
            carts.save(cart);
            return cart;
        });
    }

    private CartItem requireItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("This product is not in your cart."));
    }

    private int quantityInCart(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
