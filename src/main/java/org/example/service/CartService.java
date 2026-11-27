package org.example.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;

public class CartService {

    private final Map<Long, Cart> carts = new HashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final ProductService productService;
    private final SessionContext session;

    public CartService(ProductService productService, SessionContext session) {
        this.productService = productService;
        this.session = session;
    }

    public Cart getMyCart() {
        return cartOf(session.requireLogin());
    }

    public Cart addToCart(Long productId, int quantity) {
        User user = session.requireLogin();
        Validator.requirePositive(quantity, "Quantity");
        Product product = productService.findById(productId);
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
        return cart;
    }

    public Cart removeFromCart(Long productId) {
        Cart cart = getMyCart();
        requireItem(cart, productId);
        cart.removeItem(productId);
        return cart;
    }

    public Cart clearMyCart() {
        Cart cart = getMyCart();
        cart.clear();
        return cart;
    }

    public BigDecimal calculateMyCartTotal() {
        return getMyCart().calculateTotal();
    }

    public void clearCartOfUser(Long userId) {
        Cart cart = carts.get(userId);
        if (cart != null) {
            cart.clear();
        }
    }

    private Cart cartOf(User user) {
        return carts.computeIfAbsent(user.getId(), id -> new Cart(idSequence.incrementAndGet(), user));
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
