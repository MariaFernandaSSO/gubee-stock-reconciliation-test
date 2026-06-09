package com.gubee.stockreconciliation.infrastructure.persistence.adapter;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.StockEventRepository;
import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockEventEntity;
import com.gubee.stockreconciliation.infrastructure.persistence.repository.StockEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StockEventRepositoryAdapter implements StockEventRepository {

    private final StockEventJpaRepository stockEventJpaRepository;

    @Override
    public StockEvent save(StockEvent event) {
        var entity = StockEventEntity.builder()
            .eventId(event.getEventId())
            .type(event.getType())
            .status(event.getStatus())
            .accountId(event.getAccountId())
            .sku(event.getSku())
            .marketplace(event.getMarketplace())
            .externalOrderId(event.getExternalOrderId())
            .quantity(event.getQuantity())
            .available(event.getAvailable())
            .quantitySent(event.getQuantitySent())
            .reason(event.getReason())
            .occurredAt(event.getOccurredAt())
            .processedAt(event.getProcessedAt())
            .notes(event.getNotes())
            .build();

        var saved = stockEventJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<StockEvent> findByEventId(String eventId) {
        return stockEventJpaRepository.findByEventId(eventId)
            .map(this::toDomain);
    }

    @Override
    public List<StockEvent> findByStatus(EventStatus status) {
        return stockEventJpaRepository.findByStatus(status)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public Optional<StockEvent> findDuplicate(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace,
        EventType type
    ) {
        return stockEventJpaRepository.findByAccountIdAndSkuAndExternalOrderIdAndMarketplaceAndType(
                accountId,
                sku,
                externalOrderId,
                marketplace,
                type
            )
            .map(this::toDomain);
    }

    @Override
    public Optional<StockEvent> findProcessedOrderCreated(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace
    ) {
        return stockEventJpaRepository.findProcessedOrderCreated(
                accountId,
                sku,
                externalOrderId,
                marketplace
            )
            .map(this::toDomain);
    }

    @Override
    public Optional<StockEvent> findPendingOrderCancelled(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace
    ) {
        return stockEventJpaRepository.findPendingOrderCancelled(
                accountId,
                sku,
                externalOrderId,
                marketplace
            )
            .map(this::toDomain);
    }

    @Override
    public List<StockEvent> findAll() {
        return stockEventJpaRepository.findAll()
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public Optional<StockEvent> findProcessedRestorationOrCancellation(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace,
        EventType type
    ) {
        return stockEventJpaRepository.findProcessedRestorationOrCancellation(
                accountId,
                sku,
                externalOrderId,
                marketplace,
                type
            )
            .map(this::toDomain);
    }

    private StockEvent toDomain(StockEventEntity entity) {
        return new StockEvent(
            entity.getEventId(),
            entity.getType(),
            entity.getStatus(),
            entity.getAccountId(),
            entity.getSku(),
            entity.getMarketplace(),
            entity.getExternalOrderId(),
            entity.getQuantity(),
            entity.getAvailable(),
            entity.getQuantitySent(),
            entity.getReason(),
            entity.getOccurredAt(),
            entity.getProcessedAt(),
            entity.getNotes()
        );
    }
}

