package org.example.cli;

import org.example.service.port.CurrentUserProvider;

/** The menu of a logged-in customer, with its sub-menus. */
public class CustomerMenu implements Menu {

    private final ConsoleIO io;
    private final CurrentUserProvider session;
    private final AuthCli authCli;
    private final ProfileCli profileCli;
    private final CatalogMenu catalogMenu;
    private final CartCli cartCli;
    private final OrderCli orderCli;
    private final ReviewCli reviewCli;

    public CustomerMenu(ConsoleIO io, CurrentUserProvider session, AuthCli authCli, ProfileCli profileCli,
                        CatalogMenu catalogMenu, CartCli cartCli, OrderCli orderCli, ReviewCli reviewCli) {
        this.io = io;
        this.session = session;
        this.authCli = authCli;
        this.profileCli = profileCli;
        this.catalogMenu = catalogMenu;
        this.cartCli = cartCli;
        this.orderCli = orderCli;
        this.reviewCli = reviewCli;
    }

    @Override
    public boolean appliesTo() {
        return session.isLoggedIn() && !session.getCurrentUser().isAdmin();
    }

    @Override
    public boolean show() {
        String title = "Main menu (" + session.getCurrentUser().getName() + ")";
        int choice = io.askChoice(title, "Exit", "Browse catalog", "My cart", "Checkout and orders",
                "Reviews", "Profile and addresses", "Log out");
        switch (choice) {
            case 0:
                return false;
            case 1:
                catalogMenu.run();
                break;
            case 2:
                showCartMenu();
                break;
            case 3:
                showOrderMenu();
                break;
            case 4:
                showReviewMenu();
                break;
            case 5:
                showProfileMenu();
                break;
            case 6:
                io.runSafely(authCli::handleLogout);
                break;
            default:
                io.printError("Invalid choice.");
        }
        return true;
    }

    private void showCartMenu() {
        boolean back = false;
        while (!back) {
            int choice = io.askChoice("My cart", "Back", "Show cart", "Add a product", "Change quantity",
                    "Remove a product", "Clear cart");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    io.runSafely(cartCli::showCart);
                    break;
                case 2:
                    io.runSafely(cartCli::addToCart);
                    break;
                case 3:
                    io.runSafely(cartCli::changeQuantity);
                    break;
                case 4:
                    io.runSafely(cartCli::removeFromCart);
                    break;
                case 5:
                    io.runSafely(cartCli::clearCart);
                    break;
                default:
                    io.printError("Invalid choice.");
            }
        }
    }

    private void showOrderMenu() {
        boolean back = false;
        while (!back) {
            int choice = io.askChoice("Checkout and orders", "Back", "Start checkout from my cart",
                    "Choose shipping address", "Show final amount", "Pay for an order", "Show payment status",
                    "My orders", "Order details", "Cancel an unpaid order");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    io.runSafely(orderCli::startCheckout);
                    break;
                case 2:
                    io.runSafely(orderCli::chooseShippingAddress);
                    break;
                case 3:
                    io.runSafely(orderCli::showFinalAmount);
                    break;
                case 4:
                    io.runSafely(orderCli::payOrder);
                    break;
                case 5:
                    io.runSafely(orderCli::showPaymentStatus);
                    break;
                case 6:
                    io.runSafely(orderCli::showMyOrders);
                    break;
                case 7:
                    io.runSafely(orderCli::showOrderDetails);
                    break;
                case 8:
                    io.runSafely(orderCli::cancelOrder);
                    break;
                default:
                    io.printError("Invalid choice.");
            }
        }
    }

    private void showReviewMenu() {
        boolean back = false;
        while (!back) {
            int choice = io.askChoice("Reviews", "Back", "Write or update my review", "Show reviews of a product");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    io.runSafely(reviewCli::addReview);
                    break;
                case 2:
                    io.runSafely(reviewCli::showProductReviews);
                    break;
                default:
                    io.printError("Invalid choice.");
            }
        }
    }

    private void showProfileMenu() {
        boolean back = false;
        while (!back) {
            int choice = io.askChoice("Profile and addresses", "Back", "Show profile", "Edit profile",
                    "Show addresses", "Add address", "Edit address", "Delete address", "Choose default address");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    io.runSafely(profileCli::showProfile);
                    break;
                case 2:
                    io.runSafely(profileCli::editProfile);
                    break;
                case 3:
                    io.runSafely(profileCli::showAddresses);
                    break;
                case 4:
                    io.runSafely(profileCli::addAddress);
                    break;
                case 5:
                    io.runSafely(profileCli::editAddress);
                    break;
                case 6:
                    io.runSafely(profileCli::deleteAddress);
                    break;
                case 7:
                    io.runSafely(profileCli::chooseDefaultAddress);
                    break;
                default:
                    io.printError("Invalid choice.");
            }
        }
    }
}
