package com.gubee.stockreconciliation.infrastructure.persistence.adapter;

import com.gubee.stockreconciliation.domain.model.Stock;
import com.gubee.stockreconciliation.domain.port.out.StockRepository;
import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockEntity;
import com.gubee.stockreconciliation.infrastructure.persistence.repository.StockJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;


@Component
@RequiredArgsConstructor
public class StockRepositoryAdapter implements StockRepository {

    private final StockJpaRepository stockJpaRepository;

    @Override
    public Stock save(Stock stock) {
        var existing = stockJpaRepository.findByAccountIdAndSku(stock.getAccountId(), stock.getSku());
        StockEntity entity;
        if (existing.isPresent()) {
            entity = existing.get();
            entity.setAvailable(stock.getAvailable());
            entity.setLastUpdatedAt(stock.getLastUpdatedAt());
            entity.setLastEventId(stock.getLastEventId());
        } else {
            entity = StockEntity.builder()
                .accountId(stock.getAccountId())
                .sku(stock.getSku())
                .available(stock.getAvailable())
                .version(stock.getVersion())
                .lastUpdatedAt(stock.getLastUpdatedAt())
                .lastEventId(stock.getLastEventId())
                .build();
        }
        var saved = stockJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Stock> findByAccountIdAndSkuForUpdate(String accountId, String sku) {
        return stockJpaRepository.findByAccountIdAndSkuForUpdate(accountId, sku)
            .map(this::toDomain);
    }

    @Override
    public Optional<Stock> findByAccountIdAndSku(String accountId, String sku) {
        return stockJpaRepository.findByAccountIdAndSku(accountId, sku)
            .map(this::toDomain);
    }

    private Stock toDomain(StockEntity entity) {
        return new Stock(
            entity.getAccountId(),
            entity.getSku(),
            entity.getAvailable(),
            entity.getVersion(),
            entity.getLastUpdatedAt(),
            entity.getLastEventId()
        );
    }
}


