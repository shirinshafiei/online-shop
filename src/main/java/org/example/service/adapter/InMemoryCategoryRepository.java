package org.example.service.adapter;


import org.example.model.Category;
import org.example.service.port.CategoryRepository;

/** In-memory storage of Category objects. */
public class InMemoryCategoryRepository extends InMemoryRepository<Category> implements CategoryRepository {

    public InMemoryCategoryRepository() {
        super(Category::getId);
    }
}
