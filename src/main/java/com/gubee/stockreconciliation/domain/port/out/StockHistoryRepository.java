package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.StockHistory;

import java.util.List;

public interface StockHistoryRepository {
    StockHistory save(StockHistory history);
    List<StockHistory> findByAccountIdAndSkuOrderByOccurredAtDesc(String accountId, String sku);
}

