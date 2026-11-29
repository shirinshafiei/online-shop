package org.example;

import java.util.List;
import org.example.cli.AdminCli;
import org.example.cli.AdminMenu;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.CatalogCli;
import org.example.cli.CatalogMenu;
import org.example.cli.ConsoleFormatter;
import org.example.cli.ConsoleIO;
import org.example.cli.CustomerMenu;
import org.example.cli.GuestMenu;
import org.example.cli.MainMenu;
import org.example.cli.Menu;
import org.example.cli.OrderCli;
import org.example.cli.ProfileCli;
import org.example.cli.ReviewCli;
import org.example.cli.ScannerConsoleIO;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderAdminService;
import org.example.service.OrderService;
import org.example.service.PasswordResetService;
import org.example.service.PaymentService;
import org.example.service.PaymentVerifier;
import org.example.service.ProductCatalogService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionContext;
import org.example.service.UserService;
import org.example.service.adapter.InMemoryCartRepository;
import org.example.service.adapter.InMemoryCategoryRepository;
import org.example.service.adapter.InMemoryOrderRepository;
import org.example.service.adapter.InMemoryPaymentRepository;
import org.example.service.adapter.InMemoryProductRepository;
import org.example.service.adapter.InMemoryStockChangeRepository;
import org.example.service.adapter.InMemoryUserRepository;
import org.example.service.adapter.Pbkdf2PasswordHasher;
import org.example.service.adapter.SimulatedPaymentGateway;
import org.example.service.port.CartRepository;
import org.example.service.port.CategoryRepository;
import org.example.service.port.OrderRepository;
import org.example.service.port.PasswordHasher;
import org.example.service.port.PaymentGateway;
import org.example.service.port.PaymentRepository;
import org.example.service.port.ProductRepository;
import org.example.service.port.StockChangeRepository;
import org.example.service.port.UserRepository;

/**
 * Entry point and the only place that knows the concrete classes: it picks the adapters (details),
 * hands them to the use-case services through their abstractions, loads demo data and starts the menu.
 */
public class Main {

    public static void main(String[] args) {
        // details (adapters)
        SessionContext session = new SessionContext();
        PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
        PaymentGateway gateway = new SimulatedPaymentGateway();
        UserRepository userRepository = new InMemoryUserRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        PaymentRepository paymentRepository = new InMemoryPaymentRepository();
        StockChangeRepository stockChangeRepository = new InMemoryStockChangeRepository();

        // use cases (services)
        UserService userService = new UserService(userRepository, session);
        AddressService addressService = new AddressService(userRepository, session);
        AuthService authService = new AuthService(userService, passwordHasher, session);
        PasswordResetService passwordResetService = new PasswordResetService(userService, passwordHasher);
        CategoryService categoryService = new CategoryService(categoryRepository, session);
        ProductService productService = new ProductService(productRepository, categoryService, session);
        ProductCatalogService catalogService = new ProductCatalogService(productRepository, categoryService, session);
        CartService cartService = new CartService(cartRepository, productService, session);
        OrderService orderService = new OrderService(orderRepository, cartService, addressService, session);
        OrderAdminService orderAdminService = new OrderAdminService(orderRepository, session);
        InventoryService inventoryService = new InventoryService(stockChangeRepository, productRepository, session);
        PaymentService paymentService = new PaymentService(paymentRepository, gateway, orderService,
                inventoryService, cartService, new PaymentVerifier(paymentRepository), session);
        ReviewService reviewService = new ReviewService(productRepository, orderService, session);

        new DataSeeder().seed(userService, categoryService, productService, passwordHasher, session);

        // console
        ConsoleIO io = new ScannerConsoleIO();
        ConsoleFormatter formatter = new ConsoleFormatter();
        AuthCli authCli = new AuthCli(authService, passwordResetService, io);
        CatalogCli catalogCli = new CatalogCli(catalogService, categoryService, reviewService, io, formatter);
        CatalogMenu catalogMenu = new CatalogMenu(io, catalogCli);
        List<Menu> menus = List.of(
                new GuestMenu(io, session, authCli, catalogCli),
                new AdminMenu(io, session, authCli,
                        new AdminCli(productService, inventoryService, orderAdminService, io, formatter), catalogMenu),
                new CustomerMenu(io, session, authCli, new ProfileCli(userService, addressService, io, formatter),
                        catalogMenu, new CartCli(cartService, io, formatter),
                        new OrderCli(orderService, paymentService, addressService, io, formatter),
                        new ReviewCli(reviewService, io, formatter)));
        new MainMenu(io, menus).run();
    }
}
