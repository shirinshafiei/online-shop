package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.exception.ValidationException;

/** Use cases about stock: admin stock view and changes, automatic deduction, and the stock history. */
public class InventoryService {

    private static final int MAX_REASON_LENGTH = 200;

    private final List<StockChangeRecord> logs = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final ProductService productService;
    private final SessionContext session;

    public InventoryService(ProductService productService, SessionContext session) {
        this.productService = productService;
        this.session = session;
    }

    public List<Product> viewInventory() {
        session.requireAdmin();
        return productService.listAllProducts();
    }

    public StockChangeRecord adjustStock(Long productId, int changeAmount, String reason) {
        User admin = session.requireAdmin();
        if (changeAmount == 0) {
            throw new ValidationException("The change amount must not be zero.");
        }
        Validator.requireNotBlank(reason, "Reason");
        Validator.requireMaxLength(reason, MAX_REASON_LENGTH, "Reason");
        Product product = productService.findById(productId);
        int stockBefore = product.getStock();
        if (stockBefore + changeAmount < 0) {
            throw new ValidationException("Stock cannot become negative. Current stock: " + stockBefore + ".");
        }
        if (changeAmount > 0) {
            product.increaseStock(changeAmount);
        } else {
            product.decreaseStock(-changeAmount);
        }
        return record(product, changeAmount, stockBefore, reason.trim(), admin.getId());
    }

    public void deductStockForOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            int stockBefore = product.getStock();
            product.decreaseStock(item.getQuantity());
            record(product, -item.getQuantity(), stockBefore, "Order #" + order.getId() + " was paid",
                    order.getUser().getId());
        }
    }

    public List<StockChangeRecord> getStockHistory(Long productId) {
        session.requireAdmin();
        productService.findById(productId);
        return logs.stream()
                .filter(log -> log.getProductId().equals(productId))
                .collect(Collectors.toList());
    }

    private StockChangeRecord record(Product product, int changeAmount, int stockBefore,
                                     String reason, Long changedByUserId) {
        StockChangeRecord record = new StockChangeRecord(idSequence.incrementAndGet(), product.getId(),
                changeAmount, stockBefore, product.getStock(), reason, changedByUserId);
        logs.add(record);
        return record;
    }
}
