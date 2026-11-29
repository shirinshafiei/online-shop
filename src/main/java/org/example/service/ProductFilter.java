package org.example.service;

import org.example.model.Product;
import org.example.service.exception.ValidationException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The filter criteria a customer chose. Every criterion is one rule (a Predicate), so the catalog service
 * never changes when a new kind of filter is added (Open-Closed Principle). All arguments are optional.
 */
public class ProductFilter implements Predicate<Product> {

    private final Long categoryId;
    private final List<Predicate<Product>> rules = new ArrayList<>();

    public ProductFilter(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String brand,
                         Integer minRating, boolean inStockOnly) {
        this.categoryId = categoryId;
        if (minPrice != null) {
            Validator.requireNonNegative(minPrice, "Minimum price");
        }
        if (maxPrice != null) {
            Validator.requireNonNegative(maxPrice, "Maximum price");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationException("Minimum price must not be greater than maximum price.");
        }
        if (minRating != null) {
            Validator.requireRatingInRange(minRating);
        }
        if (categoryId != null) {
            rules.add(product -> product.getCategory().getId().equals(categoryId));
        }
        if (minPrice != null) {
            rules.add(product -> product.getPrice().compareTo(minPrice) >= 0);
        }
        if (maxPrice != null) {
            rules.add(product -> product.getPrice().compareTo(maxPrice) <= 0);
        }
        if (brand != null && !brand.isBlank()) {
            rules.add(product -> brand.trim().equalsIgnoreCase(product.getBrand()));
        }
        if (minRating != null) {
            rules.add(product -> product.getAverageRating() >= minRating);
        }
        if (inStockOnly) {
            rules.add(product -> product.getStock() > 0);
        }
    }

    public Long getCategoryId() {
        return categoryId;
    }

    @Override
    public boolean test(Product product) {
        return rules.stream().allMatch(rule -> rule.test(product));
    }
}
