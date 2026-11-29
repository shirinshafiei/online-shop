package org.example;

import java.math.BigDecimal;
import org.example.model.Category;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.CategoryService;
import org.example.service.ProductService;
import org.example.service.UserService;
import org.example.service.port.PasswordHasher;
import org.example.service.port.SessionManager;

/** Creates demo data (one admin, one customer, categories and products) when the program starts. */
public class DataSeeder {

    public static final String ADMIN_EMAIL = "admin@shop.com";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String CUSTOMER_EMAIL = "customer@shop.com";
    public static final String CUSTOMER_PASSWORD = "Customer@123";

    public void seed(UserService userService, CategoryService categoryService, ProductService productService,
                     PasswordHasher passwordHasher, SessionManager session) {
        User admin = userService.createUser("Admin", ADMIN_EMAIL, "09120000000",
                passwordHasher.hash(ADMIN_PASSWORD), UserRole.ADMIN);
        userService.createUser("Demo Customer", CUSTOMER_EMAIL, "09123456789",
                passwordHasher.hash(CUSTOMER_PASSWORD), UserRole.CUSTOMER);

        // Category and product creation are admin-only use cases, so log in as the admin while seeding.
        session.login(admin);
        Category electronics = categoryService.createCategory("Electronics");
        Category books = categoryService.createCategory("Books");
        Category clothing = categoryService.createCategory("Clothing");

        productService.createProduct("Laptop Pro 15", "15 inch laptop, 16 GB RAM, 512 GB SSD",
                new BigDecimal("1200.00"), 10, electronics.getId(), "TechBrand");
        productService.createProduct("Wireless Mouse", "Ergonomic wireless mouse",
                new BigDecimal("25.50"), 50, electronics.getId(), "TechBrand");
        productService.createProduct("Noise-Cancelling Headphones", "Over-ear Bluetooth headphones",
                new BigDecimal("180.00"), 20, electronics.getId(), "SoundMax");
        productService.createProduct("Clean Code", "A handbook of agile software craftsmanship",
                new BigDecimal("35.00"), 30, books.getId(), "Prentice Hall");
        productService.createProduct("Design Patterns", "Elements of reusable object-oriented software",
                new BigDecimal("45.00"), 15, books.getId(), "Addison-Wesley");
        productService.createProduct("Cotton T-Shirt", "Comfortable 100% cotton t-shirt",
                new BigDecimal("12.99"), 100, clothing.getId(), "WearWell");
        session.logout();
    }
}
