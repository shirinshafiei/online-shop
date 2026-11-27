package org.example.cli;

import java.util.NoSuchElementException;
import org.example.service.SessionContext;

public class MainMenu {

    private final ConsoleIO io;
    private final SessionContext session;
    private final AuthCli authCli;
    private final ProfileCli profileCli;
    private final CatalogCli catalogCli;
    private final CartCli cartCli;
    private final OrderCli orderCli;
    private final ReviewCli reviewCli;
    private final AdminCli adminCli;
    private boolean running = true;

    public MainMenu(ConsoleIO io, SessionContext session, AuthCli authCli, ProfileCli profileCli,
                    CatalogCli catalogCli, CartCli cartCli, OrderCli orderCli, ReviewCli reviewCli,
                    AdminCli adminCli) {
        this.io = io;
        this.session = session;
        this.authCli = authCli;
        this.profileCli = profileCli;
        this.catalogCli = catalogCli;
        this.cartCli = cartCli;
        this.orderCli = orderCli;
        this.reviewCli = reviewCli;
        this.adminCli = adminCli;
    }

    public void run() {
        io.println("=== Online Shop ===");
        try {
            while (running) {
                if (!session.isLoggedIn()) {
                    showGuestMenu();
                } else if (session.getCurrentUser().isAdmin()) {
                    showAdminMenu();
                } else {
                    showCustomerMenu();
                }
            }
        } catch (NoSuchElementException e) {
            io.println("");
        }
        io.println("Goodbye!");
    }

    private void showGuestMenu() {
        int choice = askChoice("Main menu (guest)", "Exit", "Register", "Log in", "Forgot password",
                "Browse products", "Search products", "Categories");
        switch (choice) {
            case 0 -> running = false;
            case 1 -> io.runSafely(authCli::handleRegister);
            case 2 -> io.runSafely(authCli::handleLogin);
            case 3 -> io.runSafely(authCli::handleForgotPassword);
            case 4 -> io.runSafely(catalogCli::showProducts);
            case 5 -> io.runSafely(catalogCli::searchProducts);
            case 6 -> io.runSafely(catalogCli::showCategories);
            default -> io.printError("Invalid choice.");
        }
    }

    private void showCustomerMenu() {
        String welcome = "Main menu (" + session.getCurrentUser().getName() + ")";
        int choice = askChoice(welcome, "Exit", "Browse catalog", "My cart", "Checkout and orders",
                "Reviews", "Profile and addresses", "Log out");
        switch (choice) {
            case 0 -> running = false;
            case 1 -> showCatalogMenu();
            case 2 -> showCartMenu();
            case 3 -> showOrderMenu();
            case 4 -> showReviewMenu();
            case 5 -> showProfileMenu();
            case 6 -> io.runSafely(authCli::handleLogout);
            default -> io.printError("Invalid choice.");
        }
    }

    private void showAdminMenu() {
        int choice = askChoice("Admin panel", "Exit", "Inventory", "Adjust stock", "Create product",
                "Edit product", "Deactivate product", "All orders", "Filter orders by status",
                "Browse catalog", "Log out");
        switch (choice) {
            case 0 -> running = false;
            case 1 -> io.runSafely(adminCli::showInventory);
            case 2 -> io.runSafely(adminCli::adjustStock);
            case 3 -> io.runSafely(adminCli::createProduct);
            case 4 -> io.runSafely(adminCli::editProduct);
            case 5 -> io.runSafely(adminCli::deactivateProduct);
            case 6 -> io.runSafely(adminCli::showAllOrders);
            case 7 -> io.runSafely(adminCli::filterOrdersByStatus);
            case 8 -> showCatalogMenu();
            case 9 -> io.runSafely(authCli::handleLogout);
            default -> io.printError("Invalid choice.");
        }
    }

    private void showCatalogMenu() {
        boolean back = false;
        while (!back) {
            int choice = askChoice("Catalog", "Back", "Show products", "Product details", "Search",
                    "Filter", "Sort", "Categories", "Products of a category");
            switch (choice) {
                case 0 -> back = true;
                case 1 -> io.runSafely(catalogCli::showProducts);
                case 2 -> io.runSafely(catalogCli::showProductDetails);
                case 3 -> io.runSafely(catalogCli::searchProducts);
                case 4 -> io.runSafely(catalogCli::filterProducts);
                case 5 -> io.runSafely(catalogCli::sortProducts);
                case 6 -> io.runSafely(catalogCli::showCategories);
                case 7 -> io.runSafely(catalogCli::showCategoryProducts);
                default -> io.printError("Invalid choice.");
            }
        }
    }

    private void showCartMenu() {
        boolean back = false;
        while (!back) {
            int choice = askChoice("My cart", "Back", "Show cart", "Add a product", "Change quantity",
                    "Remove a product", "Clear cart");
            switch (choice) {
                case 0 -> back = true;
                case 1 -> io.runSafely(cartCli::showCart);
                case 2 -> io.runSafely(cartCli::addToCart);
                case 3 -> io.runSafely(cartCli::changeQuantity);
                case 4 -> io.runSafely(cartCli::removeFromCart);
                case 5 -> io.runSafely(cartCli::clearCart);
                default -> io.printError("Invalid choice.");
            }
        }
    }

    private void showOrderMenu() {
        boolean back = false;
        while (!back) {
            int choice = askChoice("Checkout and orders", "Back", "Start checkout from my cart",
                    "Choose shipping address", "Show final amount", "Pay for an order", "Show payment status",
                    "My orders", "Order details", "Cancel an unpaid order");
            switch (choice) {
                case 0 -> back = true;
                case 1 -> io.runSafely(orderCli::startCheckout);
                case 2 -> io.runSafely(orderCli::chooseShippingAddress);
                case 3 -> io.runSafely(orderCli::showFinalAmount);
                case 4 -> io.runSafely(orderCli::payOrder);
                case 5 -> io.runSafely(orderCli::showPaymentStatus);
                case 6 -> io.runSafely(orderCli::showMyOrders);
                case 7 -> io.runSafely(orderCli::showOrderDetails);
                case 8 -> io.runSafely(orderCli::cancelOrder);
                default -> io.printError("Invalid choice.");
            }
        }
    }

    private void showReviewMenu() {
        boolean back = false;
        while (!back) {
            int choice = askChoice("Reviews", "Back", "Write or update my review", "Show reviews of a product");
            switch (choice) {
                case 0 -> back = true;
                case 1 -> io.runSafely(reviewCli::addReview);
                case 2 -> io.runSafely(reviewCli::showProductReviews);
                default -> io.printError("Invalid choice.");
            }
        }
    }

    private void showProfileMenu() {
        boolean back = false;
        while (!back) {
            int choice = askChoice("Profile and addresses", "Back", "Show profile", "Edit profile",
                    "Show addresses", "Add address", "Edit address", "Delete address", "Choose default address");
            switch (choice) {
                case 0 -> back = true;
                case 1 -> io.runSafely(profileCli::showProfile);
                case 2 -> io.runSafely(profileCli::editProfile);
                case 3 -> io.runSafely(profileCli::showAddresses);
                case 4 -> io.runSafely(profileCli::addAddress);
                case 5 -> io.runSafely(profileCli::editAddress);
                case 6 -> io.runSafely(profileCli::deleteAddress);
                case 7 -> io.runSafely(profileCli::chooseDefaultAddress);
                default -> io.printError("Invalid choice.");
            }
        }
    }

    private int askChoice(String title, String zeroLabel, String... labels) {
        io.println("");
        io.println("--- " + title + " ---");
        for (int i = 0; i < labels.length; i++) {
            io.println((i + 1) + ". " + labels[i]);
        }
        io.println("0. " + zeroLabel);
        return io.readInt("Choose: ");
    }
}
