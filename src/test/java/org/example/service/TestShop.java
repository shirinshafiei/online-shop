package org.example.service;

import java.math.BigDecimal;
import org.example.model.Address;
import org.example.model.Category;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserRole;

/** Builds a complete in-memory shop for tests. The payment gateway is a controllable stub. */
class TestShop {

    /** Gateway whose answer the test decides. */
    static class StubGateway implements PaymentGateway {
        boolean succeed = true;
        BigDecimal amountOverride;
        private int counter;

        @Override
        public PaymentResult charge(Long orderId, BigDecimal amount) {
            if (!succeed) {
                return new PaymentResult(null, false, BigDecimal.ZERO);
            }
            counter++;
            return new PaymentResult("TX-" + counter, true, amountOverride != null ? amountOverride : amount);
        }
    }

    final SessionContext session = new SessionContext();
    final PasswordHasher hasher = new PasswordHasher();
    final StubGateway gateway = new StubGateway();
    final UserService userService = new UserService(session);
    final AuthService authService = new AuthService(userService, hasher, session);
    final CategoryService categoryService = new CategoryService(session);
    final ProductService productService = new ProductService(categoryService, session);
    final CartService cartService = new CartService(productService, session);
    final OrderService orderService = new OrderService(cartService, userService, session);
    final InventoryService inventoryService = new InventoryService(productService, session);
    final PaymentService paymentService =
            new PaymentService(orderService, inventoryService, cartService, gateway, session);
    final ReviewService reviewService = new ReviewService(productService, orderService, session);

    final User admin;
    final User customer;
    final Product laptop;
    final Address address;

    TestShop() {
        admin = userService.createUser("Admin", "admin@test.com", null, hasher.hash("secret1"), UserRole.ADMIN);
        customer = userService.createUser("Sara", "sara@test.com", null, hasher.hash("secret1"), UserRole.CUSTOMER);
        session.login(admin);
        Category category = categoryService.createCategory("Electronics");
        laptop = productService.createProduct("Laptop", "A laptop", new BigDecimal("100.00"), 5,
                category.getId(), "Brand");
        session.logout();
        session.login(customer);
        address = userService.addMyAddress("Home", "Sara", "09123456789", "Iran", "Tehran", "Street 1",
                "12345", true);
        session.logout();
    }

    void loginAsCustomer() {
        session.login(customer);
    }

    void loginAsAdmin() {
        session.login(admin);
    }

    /** Logs in as the customer, puts {@code quantity} laptops in the cart and starts checkout with an address. */
    Order checkoutWithAddress(int quantity) {
        loginAsCustomer();
        cartService.addToCart(laptop.getId(), quantity);
        Order order = orderService.startCheckout();
        orderService.selectShippingAddress(order.getId(), address.getId());
        return order;
    }
}
