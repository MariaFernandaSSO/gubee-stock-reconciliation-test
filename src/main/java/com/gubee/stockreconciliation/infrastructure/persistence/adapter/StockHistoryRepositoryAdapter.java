package com.gubee.stockreconciliation.infrastructure.persistence.adapter;

import com.gubee.stockreconciliation.domain.model.StockHistory;
import com.gubee.stockreconciliation.domain.port.out.StockHistoryRepository;
import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockHistoryEntity;
import com.gubee.stockreconciliation.infrastructure.persistence.repository.StockHistoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StockHistoryRepositoryAdapter implements StockHistoryRepository {

    private final StockHistoryJpaRepository stockHistoryJpaRepository;

    @Override
    public StockHistory save(StockHistory history) {
        var entity = StockHistoryEntity.builder()
            .accountId(history.getAccountId())
            .sku(history.getSku())
            .eventId(history.getEventId())
            .eventType(history.getEventType())
            .marketplace(history.getMarketplace())
            .externalOrderId(history.getExternalOrderId())
            .delta(history.getDelta())
            .balanceBefore(history.getBalanceBefore())
            .balanceAfter(history.getBalanceAfter())
            .occurredAt(history.getOccurredAt())
            .createdAt(history.getCreatedAt())
            .description(history.getDescription())
            .build();

        var saved = stockHistoryJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<StockHistory> findByAccountIdAndSkuOrderByOccurredAtDesc(String accountId, String sku) {
        return stockHistoryJpaRepository.findByAccountIdAndSkuOrderByOccurredAtDesc(accountId, sku)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    private StockHistory toDomain(StockHistoryEntity entity) {
        return new StockHistory(
            entity.getAccountId(),
            entity.getSku(),
            entity.getEventId(),
            entity.getEventType(),
            entity.getMarketplace(),
            entity.getExternalOrderId(),
            entity.getDelta(),
            entity.getBalanceBefore(),
            entity.getBalanceAfter(),
            entity.getOccurredAt(),
            entity.getCreatedAt(),
            entity.getDescription()
        );
    }
}

