package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.Stock;

import java.util.Optional;

public interface StockRepository {
    Stock save(Stock stock);

    Optional<Stock> findByAccountIdAndSkuForUpdate(String accountId, String sku);

    Optional<Stock> findByAccountIdAndSku(String accountId, String sku);
}

