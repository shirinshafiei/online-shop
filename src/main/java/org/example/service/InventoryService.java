package org.example.service;

import java.util.List;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.exception.NotFoundException;
import org.example.service.exception.ValidationException;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.ProductRepository;
import org.example.service.port.StockChangeRecord;
import org.example.service.port.StockChangeRepository;
import org.example.service.port.StockDeduction;

/** Use cases about stock: admin stock view and changes, automatic deduction, and the stock history. */
public class InventoryService implements StockDeduction {

    private static final int MAX_REASON_LENGTH = 200;

    private final StockChangeRepository logs;
    private final ProductRepository products;
    private final CurrentUserProvider session;

    public InventoryService(StockChangeRepository logs, ProductRepository products, CurrentUserProvider session) {
        this.logs = logs;
        this.products = products;
        this.session = session;
    }

    /** Admin only: every product, including inactive ones. */
    public List<Product> viewInventory() {
        session.requireAdmin();
        return products.findAll();
    }

    /** Admin only. A positive amount increases stock, a negative one decreases it (never below zero). */
    public StockChangeRecord adjustStock(Long productId, int changeAmount, String reason) {
        User admin = session.requireAdmin();
        if (changeAmount == 0) {
            throw new ValidationException("The change amount must not be zero.");
        }
        Validator.requireNotBlank(reason, "Reason");
        Validator.requireMaxLength(reason, MAX_REASON_LENGTH, "Reason");
        Product product = requireProduct(productId);
        int stockBefore = product.getStock();
        if (stockBefore + changeAmount < 0) {
            throw new ValidationException("Stock cannot become negative. Current stock: " + stockBefore + ".");
        }
        if (changeAmount > 0) {
            product.increaseStock(changeAmount);
        } else {
            product.decreaseStock(-changeAmount);
        }
        products.save(product);
        return record(product, changeAmount, stockBefore, reason.trim(), admin.getId());
    }

    /** Called by the payment flow (no login needed): reduces the stock of every product in the order. */
    @Override
    public void deductStockForOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            int stockBefore = product.getStock();
            product.decreaseStock(item.getQuantity());
            products.save(product);
            record(product, -item.getQuantity(), stockBefore, "Order #" + order.getId() + " was paid",
                    order.getUser().getId());
        }
    }

    /** Admin only. */
    public List<StockChangeRecord> getStockHistory(Long productId) {
        session.requireAdmin();
        requireProduct(productId);
        return logs.findByProductId(productId);
    }

    private Product requireProduct(Long productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("Product not found."));
    }

    private StockChangeRecord record(Product product, int changeAmount, int stockBefore,
                                     String reason, Long changedByUserId) {
        StockChangeRecord record = new StockChangeRecord(logs.nextId(), product.getId(),
                changeAmount, stockBefore, product.getStock(), reason, changedByUserId);
        logs.save(record);
        return record;
    }
}
