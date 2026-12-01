package org.example.cli;

import org.example.service.port.CurrentUserProvider;

/** The menu of a logged-in admin. */
public class AdminMenu implements Menu {

    private final ConsoleIO io;
    private final CurrentUserProvider session;
    private final AuthCli authCli;
    private final AdminCli adminCli;
    private final CatalogMenu catalogMenu;

    public AdminMenu(ConsoleIO io, CurrentUserProvider session, AuthCli authCli, AdminCli adminCli,
                     CatalogMenu catalogMenu) {
        this.io = io;
        this.session = session;
        this.authCli = authCli;
        this.adminCli = adminCli;
        this.catalogMenu = catalogMenu;
    }

    @Override
    public boolean appliesTo() {
        return session.isLoggedIn() && session.getCurrentUser().isAdmin();
    }

    @Override
    public boolean show() {
        int choice = io.askChoice("Admin panel", "Exit", "Inventory", "Adjust stock", "Create product",
                "Edit product", "Deactivate product", "All orders", "Filter orders by status",
                "Browse catalog", "Log out");
        switch (choice) {
            case 0:
                return false;
            case 1:
                io.runSafely(adminCli::showInventory);
                break;
            case 2:
                io.runSafely(adminCli::adjustStock);
                break;
            case 3:
                io.runSafely(adminCli::createProduct);
                break;
            case 4:
                io.runSafely(adminCli::editProduct);
                break;
            case 5:
                io.runSafely(adminCli::deactivateProduct);
                break;
            case 6:
                io.runSafely(adminCli::showAllOrders);
                break;
            case 7:
                io.runSafely(adminCli::filterOrdersByStatus);
                break;
            case 8:
                catalogMenu.run();
                break;
            case 9:
                io.runSafely(authCli::handleLogout);
                break;
            default:
                io.printError("Invalid choice.");
        }
        return true;
    }
}
