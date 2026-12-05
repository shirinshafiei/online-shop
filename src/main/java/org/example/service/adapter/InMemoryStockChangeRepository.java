package org.example.service.adapter;

import org.example.service.port.StockChangeRecord;
import org.example.service.port.StockChangeRepository;

import java.util.List;
import java.util.stream.Collectors;

/** In-memory storage of the stock history. */
public class InMemoryStockChangeRepository extends InMemoryRepository<StockChangeRecord> implements StockChangeRepository {

    public InMemoryStockChangeRepository() {
        super(StockChangeRecord::getId);
    }

    @Override
    public List<StockChangeRecord> findByProductId(Long productId) {
        return findAll().stream()
                .filter(record -> record.getProductId().equals(productId))
                .collect(Collectors.toList());
    }
}
