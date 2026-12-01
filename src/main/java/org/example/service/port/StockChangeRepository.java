package org.example.service.port;

import java.util.List;

/** Storage of the stock history. */
public interface StockChangeRepository extends Repository<StockChangeRecord> {

    List<StockChangeRecord> findByProductId(Long productId);
}
