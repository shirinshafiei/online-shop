package org.example.cli;

import org.example.service.port.CurrentUserProvider;

/** The menu of a visitor who is not logged in. */
public class GuestMenu implements Menu {

    private final ConsoleIO io;
    private final CurrentUserProvider session;
    private final AuthCli authCli;
    private final CatalogCli catalogCli;

    public GuestMenu(ConsoleIO io, CurrentUserProvider session, AuthCli authCli, CatalogCli catalogCli) {
        this.io = io;
        this.session = session;
        this.authCli = authCli;
        this.catalogCli = catalogCli;
    }

    @Override
    public boolean appliesTo() {
        return !session.isLoggedIn();
    }

    @Override
    public boolean show() {
        int choice = io.askChoice("Main menu (guest)", "Exit", "Register", "Log in", "Forgot password",
                "Browse products", "Search products", "Categories");
        switch (choice) {
            case 0:
                return false;
            case 1:
                io.runSafely(authCli::handleRegister);
                break;
            case 2:
                io.runSafely(authCli::handleLogin);
                break;
            case 3:
                io.runSafely(authCli::handleForgotPassword);
                break;
            case 4:
                io.runSafely(catalogCli::showProducts);
                break;
            case 5:
                io.runSafely(catalogCli::searchProducts);
                break;
            case 6:
                io.runSafely(catalogCli::showCategories);
                break;
            default:
                io.printError("Invalid choice.");
        }
        return true;
    }
}
