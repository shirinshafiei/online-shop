package org.example.cli;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.service.InventoryService;
import org.example.service.OrderAdminService;
import org.example.service.ProductService;
import org.example.service.port.StockChangeRecord;

/** Console screens for the admin panel. Permissions are enforced by the services. */
public class AdminCli {

    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderAdminService orderService;
    private final ConsoleIO io;
    private final ConsoleFormatter formatter;

    public AdminCli(ProductService productService, InventoryService inventoryService,
                    OrderAdminService orderService, ConsoleIO io, ConsoleFormatter formatter) {
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.io = io;
        this.formatter = formatter;
    }

    public void showInventory() {
        List<Product> products = inventoryService.viewInventory();
        if (products.isEmpty()) {
            io.println("There are no products yet.");
            return;
        }
        for (Product product : products) {
            io.println(String.format("[%d] %-28s stock: %-5d %s", product.getId(), product.getName(),
                    product.getStock(), product.isActive() ? "" : "(inactive)"));
        }
    }

    public void adjustStock() {
        long productId = io.readLong("Product id: ");
        int changeAmount = io.readInt("Change amount (+ to increase, - to decrease): ");
        String reason = io.readLine("Reason: ");
        StockChangeRecord record = inventoryService.adjustStock(productId, changeAmount, reason);
        io.println("Stock changed from " + record.getStockBefore() + " to " + record.getStockAfter() + ".");
    }

    public void createProduct() {
        String name = io.readLine("Product name: ");
        String description = io.readLine("Description: ");
        BigDecimal price = io.readMoney("Price: ");
        int stock = io.readInt("Initial stock: ");
        long categoryId = io.readLong("Category id (see the catalog menu): ");
        String brand = io.readLine("Brand: ");
        Product product = productService.createProduct(name, description, price, stock, categoryId, brand);
        io.println("Product #" + product.getId() + " was created.");
    }

    public void editProduct() {
        long productId = io.readLong("Product id: ");
        Product current = productService.findById(productId);
        io.println("Press Enter to keep the current value.");
        String name = io.readLineOrKeep("Name", current.getName());
        String description = io.readLineOrKeep("Description", current.getDescription());
        BigDecimal price = io.readOptionalMoney("Price [" + formatter.formatMoney(current.getPrice()) + "]: ");
        String brand = io.readLineOrKeep("Brand", current.getBrand());
        Long categoryId = io.readOptionalLong("Category id [" + current.getCategory().getId() + "]: ");
        productService.updateProduct(productId, name, description,
                price == null ? current.getPrice() : price, brand,
                categoryId == null ? current.getCategory().getId() : categoryId);
        io.println("The product was updated.");
    }

    public void deactivateProduct() {
        long productId = io.readLong("Product id to deactivate: ");
        productService.deactivateProduct(productId);
        io.println("The product was deactivated. Old orders are not changed.");
    }

    public void showAllOrders() {
        printOrders(orderService.listAllOrders(null));
    }

    public void filterOrdersByStatus() {
        OrderStatus[] statuses = OrderStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            io.println((i + 1) + ". " + statuses[i]);
        }
        int choice = io.readInt("Status: ");
        if (choice < 1 || choice > statuses.length) {
            io.printError("Please choose one of the listed statuses.");
            return;
        }
        printOrders(orderService.listAllOrders(statuses[choice - 1]));
    }

    private void printOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            io.println("No orders found.");
            return;
        }
        for (Order order : orders) {
            io.println(formatter.formatOrderRow(order));
        }
    }
}
