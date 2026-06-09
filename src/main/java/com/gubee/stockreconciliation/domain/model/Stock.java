package com.gubee.stockreconciliation.domain.model;

import com.gubee.stockreconciliation.domain.exception.InsufficientStockException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class Stock {
    private final String accountId;
    private final String sku;
    private final int available;
    private final long version;
    private final Instant lastUpdatedAt;
    private final String lastEventId;

    public Stock debit(int quantity) {
        if (this.available - quantity < 0) {
            throw new InsufficientStockException(
                "Insufficient stock. Available: " + this.available + ", Requested: " + quantity
            );
        }
        return new Stock(
            this.accountId,
            this.sku,
            this.available - quantity,
            this.version + 1,
            Instant.now(),
            this.lastEventId
        );
    }

    public Stock credit(int quantity) {
        return new Stock(
            this.accountId,
            this.sku,
            this.available + quantity,
            this.version + 1,
            Instant.now(),
            this.lastEventId
        );
    }

    public Stock adjust(int newAvailable) {
        return new Stock(
            this.accountId,
            this.sku,
            newAvailable,
            this.version + 1,
            Instant.now(),
            this.lastEventId
        );
    }

    public Stock withLastEventId(String eventId) {
        return new Stock(
            this.accountId,
            this.sku,
            this.available,
            this.version,
            this.lastUpdatedAt,
            eventId
        );
    }
}



