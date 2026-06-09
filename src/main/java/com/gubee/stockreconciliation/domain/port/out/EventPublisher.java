package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.StockEvent;

public interface EventPublisher {
    void publish(StockEvent event);
}

