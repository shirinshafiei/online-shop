package org.example.cli;

/** The catalog sub-menu. Customers and admins both use it, so it lives in its own class. */
public class CatalogMenu {

    private final ConsoleIO io;
    private final CatalogCli catalogCli;

    public CatalogMenu(ConsoleIO io, CatalogCli catalogCli) {
        this.io = io;
        this.catalogCli = catalogCli;
    }

    /** Shows the sub-menu until the user chooses "Back". */
    public void run() {
        boolean back = false;
        while (!back) {
            int choice = io.askChoice("Catalog", "Back", "Show products", "Product details", "Search",
                    "Filter", "Sort", "Categories", "Products of a category");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    io.runSafely(catalogCli::showProducts);
                    break;
                case 2:
                    io.runSafely(catalogCli::showProductDetails);
                    break;
                case 3:
                    io.runSafely(catalogCli::searchProducts);
                    break;
                case 4:
                    io.runSafely(catalogCli::filterProducts);
                    break;
                case 5:
                    io.runSafely(catalogCli::sortProducts);
                    break;
                case 6:
                    io.runSafely(catalogCli::showCategories);
                    break;
                case 7:
                    io.runSafely(catalogCli::showCategoryProducts);
                    break;
                default:
                    io.printError("Invalid choice.");
            }
        }
    }
}
