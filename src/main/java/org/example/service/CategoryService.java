package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.example.model.Category;
import org.example.service.exception.DuplicateException;
import org.example.service.exception.NotFoundException;

public class CategoryService {

    private final Map<Long, Category> categories = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();
    private final SessionContext session;

    public CategoryService(SessionContext session) {
        this.session = session;
    }

    public Category createCategory(String name) {
        session.requireAdmin();
        Validator.requireNotBlank(name, "Category name");
        boolean exists = categories.values().stream()
                .anyMatch(category -> category.getName().equalsIgnoreCase(name.trim()));
        if (exists) {
            throw new DuplicateException("A category with this name already exists.");
        }
        Category category = new Category(idSequence.incrementAndGet(), name.trim());
        categories.put(category.getId(), category);
        return category;
    }

    public List<Category> listActiveCategories() {
        return categories.values().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    public Category findActiveById(Long categoryId) {
        Category category = categories.get(categoryId);
        if (category == null || !category.isActive()) {
            throw new NotFoundException("Category not found.");
        }
        return category;
    }
}
