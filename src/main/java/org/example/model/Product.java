package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Product {

    private final Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private boolean active;
    private Category category;
    private String brand;
    private final List<String> images;
    private final LocalDateTime createdAt;
    private int soldCount;
    private final List<Review> reviews = new ArrayList<>();

    public Product(Long id, String name, String description, BigDecimal price, int stock,
                   Category category, String brand, List<String> images) {
        this.id = Objects.requireNonNull(id, "id");
        Guard.requireText(name, "Product name");
        Guard.requireNonNegative(price, "Price");
        Guard.requireNonNegative(stock, "Stock");
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = Objects.requireNonNull(category, "category");
        this.brand = brand;
        this.images = images == null ? new ArrayList<>() : new ArrayList<>(images);
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.soldCount = 0;
        this.category.addProduct(this);
    }

    public void updateName(String name) {
        Guard.requireText(name, "Product name");
        this.name = name;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void updatePrice(BigDecimal price) {
        Guard.requireNonNegative(price, "Price");
        this.price = price;
    }

    public void updateBrand(String brand) {
        this.brand = brand;
    }

    public void changeCategory(Category category) {
        Objects.requireNonNull(category, "category");
        this.category.removeProduct(this);
        this.category = category;
        this.category.addProduct(this);
    }

    public void increaseStock(int quantity) {
        Guard.requirePositive(quantity, "Quantity");
        this.stock += quantity;
    }

    public void decreaseStock(int quantity) {
        Guard.requirePositive(quantity, "Quantity");
        if (quantity > stock) {
            throw new IllegalStateException("Not enough stock for product '" + name + "'.");
        }
        this.stock -= quantity;
    }

    public boolean isAvailable(int quantity) {
        return active && quantity >= 1 && stock >= quantity;
    }

    public void increaseSoldCount(int quantity) {
        Guard.requirePositive(quantity, "Quantity");
        this.soldCount += quantity;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addReview(Review review) {
        Objects.requireNonNull(review, "review");
        if (!review.isValid()) {
            throw new IllegalArgumentException("The review is not valid.");
        }
        reviews.add(review);
    }

    public double getAverageRating() {
        return reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public Category getCategory() {
        return category;
    }

    public String getBrand() {
        return brand;
    }

    public List<String> getImages() {
        return Collections.unmodifiableList(images);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }
}
