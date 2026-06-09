package com.gubee.stockreconciliation.domain.model;

import com.gubee.stockreconciliation.domain.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class StockHistory {
    private final String accountId;
    private final String sku;
    private final String eventId;
    private final EventType eventType;
    private final String marketplace;
    private final String externalOrderId;
    private final int delta;
    private final int balanceBefore;
    private final int balanceAfter;
    private final Instant occurredAt;
    private final Instant createdAt;
    private final String description;

    public static StockHistory create(
        String accountId,
        String sku,
        String eventId,
        EventType eventType,
        String marketplace,
        String externalOrderId,
        int delta,
        int balanceBefore,
        int balanceAfter,
        Instant occurredAt,
        String description
    ) {
        return new StockHistory(
            accountId,
            sku,
            eventId,
            eventType,
            marketplace,
            externalOrderId,
            delta,
            balanceBefore,
            balanceAfter,
            occurredAt,
            Instant.now(),
            description
        );
    }
}



