package org.example.service.port;

import java.time.LocalDateTime;

/** One entry of the stock history: who changed the stock of which product, by how much and why. */
public class StockChangeRecord {

    private final Long id;
    private final Long productId;
    private final int changeAmount;
    private final int stockBefore;
    private final int stockAfter;
    private final String reason;
    private final Long changedByUserId;
    private final LocalDateTime createdAt;

    public StockChangeRecord(Long id, Long productId, int changeAmount, int stockBefore,
                             int stockAfter, String reason, Long changedByUserId) {
        this.id = id;
        this.productId = productId;
        this.changeAmount = changeAmount;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
        this.reason = reason;
        this.changedByUserId = changedByUserId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getChangeAmount() {
        return changeAmount;
    }

    public int getStockBefore() {
        return stockBefore;
    }

    public int getStockAfter() {
        return stockAfter;
    }

    public String getReason() {
        return reason;
    }

    public Long getChangedByUserId() {
        return changedByUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
