package com.gubee.stockreconciliation.infrastructure.persistence.repository;

import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockHistoryJpaRepository extends JpaRepository<StockHistoryEntity, Long> {

    List<StockHistoryEntity> findByAccountIdAndSkuOrderByOccurredAtDesc(String accountId, String sku);
}

