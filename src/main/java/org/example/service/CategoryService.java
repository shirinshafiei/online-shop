package org.example.service;

import java.util.List;
import java.util.stream.Collectors;
import org.example.model.Category;
import org.example.service.exception.DuplicateException;
import org.example.service.exception.NotFoundException;
import org.example.service.port.CategoryRepository;
import org.example.service.port.CurrentUserProvider;

/** Use cases about product categories. */
public class CategoryService {

    private final CategoryRepository categories;
    private final CurrentUserProvider session;

    public CategoryService(CategoryRepository categories, CurrentUserProvider session) {
        this.categories = categories;
        this.session = session;
    }

    /** Admin only. */
    public Category createCategory(String name) {
        session.requireAdmin();
        Validator.requireNotBlank(name, "Category name");
        boolean exists = categories.findAll().stream()
                .anyMatch(category -> category.getName().equalsIgnoreCase(name.trim()));
        if (exists) {
            throw new DuplicateException("A category with this name already exists.");
        }
        Category category = new Category(categories.nextId(), name.trim());
        categories.save(category);
        return category;
    }

    public List<Category> listActiveCategories() {
        return categories.findAll().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    public Category findActiveById(Long categoryId) {
        return categories.findById(categoryId)
                .filter(Category::isActive)
                .orElseThrow(() -> new NotFoundException("Category not found."));
    }
}
