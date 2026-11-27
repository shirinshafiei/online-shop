package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItem {

    private final Product product;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final Order order;

    public OrderItem(Product product, int quantity, Order order) {
        this.product = Objects.requireNonNull(product, "product");
        this.order = Objects.requireNonNull(order, "order");
        Guard.requirePositive(quantity, "Quantity");
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public BigDecimal calculateSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public Order getOrder() {
        return order;
    }
}
