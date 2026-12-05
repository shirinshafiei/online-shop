package org.example.service.adapter;


import org.example.model.Product;
import org.example.service.port.ProductRepository;

/** In-memory storage of Product objects. */
public class InMemoryProductRepository extends InMemoryRepository<Product> implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::getId);
    }
}
