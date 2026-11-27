package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Category {

    private final Long id;
    private String name;
    private boolean active;
    private final List<Product> products = new ArrayList<>();

    public Category(Long id, String name) {
        this.id = Objects.requireNonNull(id, "id");
        Guard.requireText(name, "Category name");
        this.name = name;
        this.active = true;
    }

    public void updateName(String name) {
        Guard.requireText(name, "Category name");
        this.name = name;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    void addProduct(Product product) {
        if (!products.contains(product)) {
            products.add(product);
        }
    }

    void removeProduct(Product product) {
        products.remove(product);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }
}
