package org.example;

import org.example.cli.AdminCli;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.ConsoleFormatter;
import org.example.cli.ConsoleIO;
import org.example.cli.MainMenu;
import org.example.cli.OrderCli;
import org.example.cli.ProfileCli;
import org.example.cli.ReviewCli;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionContext;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

public class Main {

    public static void main(String[] args) {
        SessionContext session = new SessionContext();
        PasswordHasher passwordHasher = new PasswordHasher();
        PaymentGateway gateway = new SimulatedPaymentGateway();

        UserService userService = new UserService(session);
        AuthService authService = new AuthService(userService, passwordHasher, session);
        CategoryService categoryService = new CategoryService(session);
        ProductService productService = new ProductService(categoryService, session);
        CartService cartService = new CartService(productService, session);
        OrderService orderService = new OrderService(cartService, userService, session);
        InventoryService inventoryService = new InventoryService(productService, session);
        PaymentService paymentService = new PaymentService(orderService, inventoryService, cartService, gateway, session);
        ReviewService reviewService = new ReviewService(productService, orderService, session);

        new DataSeeder().seed(userService, categoryService, productService, passwordHasher, session);

        ConsoleIO io = new ConsoleIO();
        ConsoleFormatter formatter = new ConsoleFormatter();
        MainMenu mainMenu = new MainMenu(io, session,
                new AuthCli(authService, io),
                new ProfileCli(userService, io, formatter),
                new CatalogCli(productService, categoryService, reviewService, io, formatter),
                new CartCli(cartService, io, formatter),
                new OrderCli(orderService, paymentService, userService, io, formatter),
                new ReviewCli(reviewService, io, formatter),
                new AdminCli(productService, inventoryService, orderService, io, formatter));
        mainMenu.run();
    }
}
