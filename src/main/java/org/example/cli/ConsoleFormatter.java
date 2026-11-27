package org.example.cli;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;

public class ConsoleFormatter {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MONEY_SCALE = 2;

    public String formatMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP).toPlainString();
    }

    public String formatProductRow(Product product) {
        return String.format("[%d] %-28s %10s | stock: %-4d | rating: %.1f | %s",
                product.getId(), product.getName(), formatMoney(product.getPrice()),
                product.getStock(), product.getAverageRating(), product.getCategory().getName());
    }

    public String formatProductDetails(Product product, List<Review> reviews) {
        StringBuilder text = new StringBuilder();
        text.append("Product #").append(product.getId()).append(": ").append(product.getName()).append('\n');
        text.append("Description: ").append(valueOrDash(product.getDescription())).append('\n');
        text.append("Price: ").append(formatMoney(product.getPrice())).append('\n');
        text.append("Brand: ").append(valueOrDash(product.getBrand())).append('\n');
        text.append("Category: ").append(product.getCategory().getName()).append('\n');
        text.append("Stock: ").append(product.getStock() > 0 ? product.getStock() + " available" : "out of stock")
                .append('\n');
        text.append("Images: ").append(product.getImages().isEmpty() ? "-" : String.join(", ", product.getImages()))
                .append('\n');
        text.append(String.format("Average rating: %.1f (%d review(s))%n", product.getAverageRating(), reviews.size()));
        text.append(formatReviews(reviews));
        return text.toString();
    }

    public String formatReviews(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return "No reviews yet.";
        }
        StringBuilder text = new StringBuilder();
        for (Review review : reviews) {
            text.append("- ").append(maskName(review.getUser().getName()))
                    .append(" (").append(review.getRating()).append("/5): ")
                    .append(review.getText()).append('\n');
        }
        return text.toString().stripTrailing();
    }

    public String formatCart(Cart cart) {
        if (cart.isEmpty()) {
            return "Your cart is empty.";
        }
        StringBuilder text = new StringBuilder();
        for (CartItem item : cart.getItems()) {
            text.append(String.format("[%d] %-28s %s x %d = %s%n", item.getProduct().getId(),
                    item.getProduct().getName(), formatMoney(item.getProduct().getPrice()),
                    item.getQuantity(), formatMoney(item.calculateSubtotal())));
        }
        text.append("Total: ").append(formatMoney(cart.calculateTotal()));
        return text.toString();
    }

    public String formatOrderRow(Order order) {
        return String.format("Order #%d | %-15s | total: %10s | %s | customer: %s", order.getId(),
                order.getStatus(), formatMoney(order.getTotalAmount()),
                order.getCreatedAt().format(DATE_FORMAT), order.getUser().getName());
    }

    public String formatOrderDetails(Order order) {
        StringBuilder text = new StringBuilder();
        text.append("Order #").append(order.getId()).append('\n');
        text.append("Status: ").append(order.getStatus()).append('\n');
        text.append("Date: ").append(order.getCreatedAt().format(DATE_FORMAT)).append('\n');
        text.append("Items:\n");
        for (OrderItem item : order.getItems()) {
            text.append(String.format("  %-28s %s x %d = %s%n", item.getProduct().getName(),
                    formatMoney(item.getUnitPrice()), item.getQuantity(), formatMoney(item.calculateSubtotal())));
        }
        text.append("Shipping address: ")
                .append(order.getShippingAddress() == null ? "not selected yet" : order.getShippingAddress())
                .append('\n');
        text.append("Total: ").append(formatMoney(order.getTotalAmount()));
        return text.toString();
    }

    public String formatAddress(Address address) {
        return String.format("[%d] %s%s | %s, %s, %s, %s (%s) | tel: %s", address.getId(), address.getTitle(),
                address.isDefault() ? " (default)" : "", address.getRecipientName(), address.getAddressLine(),
                address.getCity(), address.getCountry(), address.getPostalCode(), address.getPhoneNumber());
    }

    public String formatProfile(User user) {
        return "Name: " + user.getName() + '\n'
                + "Email: " + valueOrDash(user.getEmail()) + '\n'
                + "Phone: " + valueOrDash(user.getPhoneNumber()) + '\n'
                + "Role: " + user.getRole();
    }

    private String maskName(String name) {
        return name.isEmpty() ? "***" : name.charAt(0) + "***";
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
