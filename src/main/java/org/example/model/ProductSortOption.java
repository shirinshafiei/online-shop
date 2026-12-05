package org.example.model;

import java.util.Comparator;

/**
 * The only sort orders a customer may choose for the product list.
 * Every option carries its own comparator, so a new sort order is added by adding one constant
 * and no sorting code has to be changed (Open-Closed Principle).
 */
public enum ProductSortOption {
    CHEAPEST(Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE(Comparator.comparing(Product::getPrice).reversed()),
    NEWEST(Comparator.comparing(Product::getCreatedAt).thenComparing(Product::getId).reversed()),
    MOST_POPULAR(Comparator.comparingInt(Product::getSoldCount).reversed()),
    HIGHEST_RATED(Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final Comparator<Product> comparator;

    ProductSortOption(Comparator<Product> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}
