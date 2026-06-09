package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.domain.model.StockEvent;

import java.util.List;
import java.util.Optional;

public interface StockEventRepository {
    StockEvent save(StockEvent event);

    Optional<StockEvent> findByEventId(String eventId);

    List<StockEvent> findByStatus(EventStatus status);

    Optional<StockEvent> findDuplicate(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace,
        EventType type
    );

    Optional<StockEvent> findProcessedOrderCreated(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace
    );

    Optional<StockEvent> findPendingOrderCancelled(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace
    );

    Optional<StockEvent> findProcessedRestorationOrCancellation(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace,
        EventType type
    );

    List<StockEvent> findAll();
}

